package mci.dibse.crazylabyrinth.gameserver.idea.infrastructure.management;

import jakarta.annotation.PreDestroy;
import lombok.Getter;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.repository.GameRepository;
import mci.dibse.crazylabyrinth.gameserver.idea.infrastructure.management.client.ManagementServerClient;
import mci.dibse.crazylabyrinth.gameserver.idea.infrastructure.management.dto.GameServerRegistration;
import mci.dibse.crazylabyrinth.gameserver.idea.infrastructure.management.dto.GameServerResponse;
import mci.dibse.crazylabyrinth.gameserver.idea.infrastructure.management.dto.GameServerUpdate;
import mci.dibse.crazylabyrinth.gameserver.idea.infrastructure.management.dto.enums.ServerStatus;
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
 * Service responsible for managing the lifecycle of the game server's registration with the management server.
 * <p>
 * Handles initial registration, periodic heartbeats, and graceful deregistration.
 * Uses GameRepository for the current game state and ManagementServerClient for communication.
 * </p>
 */
@Service
public class ManagementServerLifecycleService {

    /** Logger for lifecycle and heartbeat events. */
    private static final Logger log = LoggerFactory.getLogger(ManagementServerLifecycleService.class);

    /** Client for communicating with the management server. */
    private final ManagementServerClient client;
    /** Repository for accessing current game state. */
    private final GameRepository gameRepository;

    /** Server name for registration. */
    private final String serverName;
    /** Server URI for registration. */
    private final String serverUri;
    /** Server port for WebSocket connections. */
    private final int serverPort;
    /** WebSocket endpoint path. */
    private final String websocketEndpoint;
    /** Maximum number of players allowed. */
    private final int maxPlayers;
    /** Heartbeat interval in seconds. */
    private final long heartbeatIntervalSeconds;
    /** Whether to auto-register on startup. */
    private final boolean autoRegister;

    /** Registered server ID from management server. */
    @Getter
    private String registeredServerId;
    /** Scheduler for periodic heartbeat tasks. */
    private ScheduledExecutorService scheduler;

    /**
     * Constructs the lifecycle service with required dependencies and configuration.
     * @param client ManagementServerClient for communication
     * @param gameRepository GameRepository for game state
     * @param serverName Name of the server
     * @param serverUri URI of the server
     * @param serverPort WebSocket port
     * @param websocketEndpoint WebSocket endpoint path
     * @param maxPlayers Maximum allowed players
     * @param heartbeatIntervalSeconds Heartbeat interval in seconds
     * @param autoRegister Whether to auto-register on startup
     */
    public ManagementServerLifecycleService(
            ManagementServerClient client,
            GameRepository gameRepository,
            @Value("${management.server.name:Crazy Labyrinth Game Server}") String serverName,
            @Value("${management.server.uri:}") String serverUri,
            @Value("${game.server.websocket.port:9000}") int serverPort,
            @Value("${game.server.websocket.allowed-origins:/game}") String websocketEndpoint,
            @Value("${game.lobby.max-players:4}") int maxPlayers,
            @Value("${management.server.heartbeat.interval.seconds:30}") long heartbeatIntervalSeconds,
            @Value("${management.server.auto-register:false}") boolean autoRegister) {
        this.client = client;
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
        if (autoRegister && client.isConfigured()) {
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

        if (!client.isConfigured()) {
            log.error("Cannot register: Management server is not configured");
            return;
        }

        String uri = determineServerUri();
        if (uri == null || uri.trim().isEmpty()) {
            log.error("Cannot register: Server URI is not configured");
            return;
        }

        GameServerRegistration registration = new GameServerRegistration(serverName, uri, maxPlayers);
        GameServerResponse response = client.registerServer(registration);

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
            boolean success = client.unregisterServer(registeredServerId);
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
            ServerStatus status = determineServerStatus(game);

            GameServerUpdate update = new GameServerUpdate(currentPlayers, status);
            boolean success = client.updateServer(registeredServerId, update);

            if (success) {
                log.debug("Heartbeat sent successfully. Players: {}, Status: {}", currentPlayers, status);
            } else {
                log.warn("Failed to send heartbeat");
            }
        } catch (Exception e) {
            log.error("Error sending heartbeat", e);
        }
    }

    /**
     * Determines the current server status based on the domain game state.
     * @param game the current game instance
     * @return the corresponding ServerStatus
     */
    private ServerStatus determineServerStatus(Game game) {
        if (game == null) {
            return ServerStatus.LOBBY;
        }

        if (game.getStatus() == GameStatus.IN_PROGRESS) {
            return ServerStatus.IN_GAME;
        } else if (game.getStatus() == GameStatus.FINISHED) {
            return ServerStatus.LOBBY;
        } else {
            return ServerStatus.LOBBY;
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