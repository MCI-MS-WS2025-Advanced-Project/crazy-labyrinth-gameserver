package mci.dibse.crazylabyrinth.gameserver.infrastructure.management;

import jakarta.annotation.PreDestroy;
import lombok.Getter;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.management.client.ManagementServerClient;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.management.dto.GameServerRegistration;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.management.dto.GameServerResponse;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.management.dto.GameServerUpdate;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.management.dto.enums.ServerStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.Enumeration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Service for managing the game server's lifecycle with the management server.
 * <p>
 * Handles server registration on startup, periodic heartbeat updates to indicate
 * availability, and graceful deregistration on shutdown. Enables the central
 * management server to track and coordinate multiple game server instances.
 * </p>
 */
@Service
public class ManagementServerLifecycleService {

    /**
     * Logger for lifecycle events, registration, and heartbeat operations.
     */
    private static final Logger log = LoggerFactory.getLogger(ManagementServerLifecycleService.class);

    /**
     * HTTP client for communicating with the management server.
     */
    private final ManagementServerClient managementServerClient;

    /**
     * Repository for accessing the current game state.
     */
    private final GameRepositoryPort gameRepository;

    /**
     * The name of this game server instance.
     */
    private final String serverName;

    /**
     * The URI (host) where this game server is running.
     */
    private final String serverUri;

    /**
     * The port number for WebSocket connections.
     */
    private final int serverPort;

    /**
     * The WebSocket endpoint path for game connections.
     */
    private final String websocketEndpoint;

    /**
     * Maximum number of concurrent players allowed in a game.
     */
    private final int maxPlayers;

    /**
     * Interval in seconds between heartbeat updates to the management server.
     */
    private final long heartbeatIntervalSeconds;

    /**
     * Whether to automatically register with the management server on startup.
     */
    private final boolean autoRegister;

    /**
     * The server ID assigned by the management server upon registration.
     */
    @Getter
    private String registeredServerId;

    /**
     * Scheduler for executing periodic heartbeat tasks.
     */
    private ScheduledExecutorService scheduler;

    /**
     * Constructs the lifecycle service with required dependencies and configuration values.
     * @param managementServerClient HTTP client for management server communication
     * @param gameRepository repository for accessing game state
     * @param serverName name of this game server instance
     * @param serverUri URI where this game server is running
     * @param serverPort port for WebSocket connections
     * @param websocketEndpoint WebSocket endpoint path
     * @param maxPlayers maximum concurrent players allowed
     * @param heartbeatIntervalSeconds interval between heartbeats in seconds
     * @param autoRegister whether to auto-register on startup
     */
    public ManagementServerLifecycleService(
            ManagementServerClient managementServerClient,
            GameRepositoryPort gameRepository,
            @Value("${management.server.name}") String serverName,
            @Value("${management.server.uri}") String serverUri,
            @Value("${game.server.websocket.port}") int serverPort,
            @Value("${game.server.websocket.allowed-origins}") String websocketEndpoint,
            @Value("${game.lobby.max-players}") int maxPlayers,
            @Value("${management.server.heartbeat.interval.seconds}") long heartbeatIntervalSeconds,
            @Value("${management.server.auto-register}") boolean autoRegister) {
        this.managementServerClient = managementServerClient;
        this.gameRepository = gameRepository;
        this.serverName = serverName;
        this.serverUri = serverUri;
        this.serverPort = serverPort;
        this.websocketEndpoint = websocketEndpoint;
        this.maxPlayers = maxPlayers;
        this.heartbeatIntervalSeconds = heartbeatIntervalSeconds;
        this.autoRegister = autoRegister;
    }

    /**
     * Initializes the service after application context is ready.
     * Registers with the management server if auto-registration is enabled.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        if (autoRegister && managementServerClient.isConfigured()) {
            log.info("Auto-registration enabled, registering with management server");
            register();
        } else {
            log.info("Auto-registration disabled or management server not configured. Skipping registration.");
        }
    }

    /**
     * Manually registers the server with the management server and starts the heartbeat.
     */
    public void register() {
        if (registeredServerId != null) {
            log.warn("Server is already registered with ID: {}", registeredServerId);
            return;
        }

        if (!managementServerClient.isConfigured()) {
            log.error("Cannot register: Management server is not configured");
            return;
        }

        String uri = determineServerUri();
        if (uri == null || uri.trim().isEmpty()) {
            log.error("Cannot register: Server URI is not configured");
            return;
        }

        GameServerRegistration registration = new GameServerRegistration(serverName, uri, maxPlayers);
        GameServerResponse response = managementServerClient.registerServer(registration);

        if (response != null && response.getId() != null) {
            registeredServerId = response.getId();
            log.info("Successfully registered with management server. Server ID: {}", registeredServerId);
            startHeartbeat();
        } else {
            log.error("Failed to register with management server");
        }
    }

    /**
     * Unregisters the server from the management server and stops the heartbeat.
     */
    @PreDestroy
    public void unregister() {
        stopHeartbeat();

        if (registeredServerId != null) {
            log.info("Unregistering server from management server");
            boolean success = managementServerClient.unregisterServer(registeredServerId);
            if (success) {
                registeredServerId = null;
            }
        }
    }

    /**
     * Checks if the server is currently registered with the management server.
     * @return true if registered, false otherwise
     */
    public boolean isRegistered() {
        return registeredServerId != null;
    }

    /**
     * Starts the periodic heartbeat scheduler.
     */
    private void startHeartbeat() {
        if (scheduler != null && !scheduler.isShutdown()) {
            log.warn("Heartbeat scheduler is already running");
            return;
        }

        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r, "management-server-heartbeat");
            thread.setDaemon(true);
            return thread;
        });

        sendHeartbeat();

        scheduler.scheduleAtFixedRate(
                this::sendHeartbeat,
                heartbeatIntervalSeconds,
                heartbeatIntervalSeconds,
                TimeUnit.SECONDS);

        log.info("Started heartbeat scheduler with interval: {} seconds", heartbeatIntervalSeconds);
    }

    /**
     * Stops the heartbeat scheduler.
     */
    private void stopHeartbeat() {
        if (scheduler != null) {
            log.info("Stopping heartbeat scheduler");
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
            scheduler = null;
        }
    }

    /**
     * Sends a heartbeat update to the management server with current player count and status.
     */
    private void sendHeartbeat() {
        if (registeredServerId == null) {
            log.warn("Cannot send heartbeat: server is not registered");
            return;
        }

        try {
            Game game = gameRepository.getGame();

            int currentPlayers = (game != null) ? game.getPlayers().size() : 0;
            boolean gameInProgress = game != null && game.getStatus() == GameStatus.IN_PROGRESS;

            ServerStatus status = gameInProgress ? ServerStatus.IN_GAME : ServerStatus.LOBBY;
            GameServerUpdate update = new GameServerUpdate(currentPlayers, status);
            boolean success = managementServerClient.updateServer(registeredServerId, update);

            if (success) {
                log.debug("Heartbeat sent successfully. Players: {}, Status: {}",
                        currentPlayers, status);
            } else {
                log.warn("Failed to send heartbeat");
            }
        } catch (Exception e) {
            log.error("Error sending heartbeat", e);
        }
    }


    /**
     * Determines the server URI for registration, either from configuration or auto-detection.
     * @return the server URI as a string
     */
    private String determineServerUri() {
        if (serverUri != null && !serverUri.trim().isEmpty()) {
            log.info("Using configured server URI: {}", serverUri);
            return serverUri;
        }

        log.info("Auto-detecting server URI (IP and port)...");
        String ipAddress = detectServerIpAddress();

        if (ipAddress == null) {
            log.error("Failed to auto-detect server IP address");
            return null;
        }

        String endpoint = websocketEndpoint.startsWith("/") ? websocketEndpoint : "/" + websocketEndpoint;
        String autoDetectedUri = String.format("ws://%s:%d%s", ipAddress, serverPort, endpoint);
        log.info("Auto-detected server URI: {}", autoDetectedUri);
        return autoDetectedUri;
    }

    /**
     * Detects the best IP address for the server to use in its URI.
     * @return the detected IP address as a string
     */
    private String detectServerIpAddress() {
        try {
            InetAddress bestAddress = null;
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface networkInterface = interfaces.nextElement();
                if (networkInterface.isLoopback() || !networkInterface.isUp()) continue;

                Enumeration<InetAddress> addresses = networkInterface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress address = addresses.nextElement();
                    if (address.getAddress().length != 4) continue; // IPv4 only
                    if (address.isLoopbackAddress() || address.isLinkLocalAddress()) continue;

                    if (address.isSiteLocalAddress()) {
                        bestAddress = address;
                    } else if (bestAddress == null || !bestAddress.isSiteLocalAddress()) {
                        bestAddress = address;
                    }
                }
            }

            if (bestAddress != null) {
                return bestAddress.getHostAddress();
            }

            log.warn("No suitable network interface found, using localhost fallback");
            return InetAddress.getLocalHost().getHostAddress();

        } catch (SocketException | UnknownHostException e) {
            log.error("Failed to detect server IP address", e);
            return null;
        }
    }
}
