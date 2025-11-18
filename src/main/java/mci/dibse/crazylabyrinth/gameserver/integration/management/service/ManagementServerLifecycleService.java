package mci.dibse.crazylabyrinth.gameserver.integration.management.service;

import jakarta.annotation.PreDestroy;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.Enumeration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import mci.dibse.crazylabyrinth.gameserver.integration.management.client.ManagementServerClient;
import mci.dibse.crazylabyrinth.gameserver.integration.management.dto.GameServerRegistration;
import mci.dibse.crazylabyrinth.gameserver.integration.management.dto.GameServerResponse;
import mci.dibse.crazylabyrinth.gameserver.integration.management.dto.GameServerUpdate;
import mci.dibse.crazylabyrinth.gameserver.integration.management.dto.enums.ServerStatus;
import mci.dibse.crazylabyrinth.gameserver.service.GameService;
import mci.dibse.crazylabyrinth.gameserver.service.LobbyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/**
 * Service responsible for managing the lifecycle of the game server's registration with the
 * management server. Handles initial registration, periodic heartbeats, and graceful
 * deregistration.
 */
@Service
public class ManagementServerLifecycleService {

    private static final Logger log =
            LoggerFactory.getLogger(ManagementServerLifecycleService.class);

    private final ManagementServerClient client;
    private final LobbyService lobbyService;
    private final GameService gameService;

    private final String serverName;
    private final String serverUri;
    private final int serverPort;
    private final String websocketEndpoint;
    private final int maxPlayers;
    private final long heartbeatIntervalSeconds;
    private final boolean autoRegister;

    private String registeredServerId;
    private ScheduledExecutorService scheduler;

    public ManagementServerLifecycleService(
            ManagementServerClient client,
            LobbyService lobbyService,
            GameService gameService,
            @Value("${management.server.name:Crazy Labyrinth Game Server}") String serverName,
            @Value("${management.server.uri:}") String serverUri,
            @Value("${game.server.websocket.port:9000}") int serverPort,
            @Value("${game.server.websocket.allowed-origins:/game}") String websocketEndpoint,
            @Value("${game.lobby.max-players:4}") int maxPlayers,
            @Value("${management.server.heartbeat.interval.seconds:30}") long heartbeatIntervalSeconds,
            @Value("${management.server.auto-register:false}") boolean autoRegister) {
        this.client = client;
        this.lobbyService = lobbyService;
        this.gameService = gameService;
        this.serverName = serverName;
        this.serverUri = serverUri;
        this.serverPort = serverPort;
        this.websocketEndpoint = websocketEndpoint;
        this.maxPlayers = maxPlayers;
        this.heartbeatIntervalSeconds = heartbeatIntervalSeconds;
        this.autoRegister = autoRegister;
    }

    /**
     * Initialize the service after application context is ready. If auto-register is enabled,
     * registers with the management server and starts the heartbeat.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        if (autoRegister && client.isConfigured()) {
            log.info("Auto-registration enabled, registering with management server");
            register();
        } else {
            log.info(
                    "Auto-registration disabled or management server not configured. "
                            + "Skipping registration.");
        }
    }

    /**
     * Manually register the server with the management server and start the heartbeat.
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

        GameServerRegistration registration =
                new GameServerRegistration(serverName, uri, maxPlayers);
        GameServerResponse response = client.registerServer(registration);

        if (response != null && response.getId() != null) {
            registeredServerId = response.getId();
            log.info("Successfully registered with management server. Server ID: {}",
                    registeredServerId);
            startHeartbeat();
        } else {
            log.error("Failed to register with management server");
        }
    }

    /**
     * Unregister the server from the management server and stop the heartbeat.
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
     * Start the periodic heartbeat to the management server.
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

        // Send initial heartbeat immediately
        sendHeartbeat();

        // Schedule periodic heartbeats
        scheduler.scheduleAtFixedRate(
                this::sendHeartbeat,
                heartbeatIntervalSeconds,
                heartbeatIntervalSeconds,
                TimeUnit.SECONDS);

        log.info("Started heartbeat scheduler with interval: {} seconds", heartbeatIntervalSeconds);
    }

    /**
     * Stop the periodic heartbeat.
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
     * Send a heartbeat update to the management server.
     */
    private void sendHeartbeat() {
        if (registeredServerId == null) {
            log.warn("Cannot send heartbeat: server is not registered");
            return;
        }

        try {
            int currentPlayers = lobbyService.getPlayerCount();
            ServerStatus status = determineServerStatus();

            GameServerUpdate update = new GameServerUpdate(currentPlayers, status);
            boolean success = client.updateServer(registeredServerId, update);

            if (success) {
                log.debug(
                        "Heartbeat sent successfully. Players: {}, Status: {}",
                        currentPlayers,
                        status);
            } else {
                log.warn("Failed to send heartbeat");
            }
        } catch (Exception e) {
            log.error("Error sending heartbeat", e);
        }
    }

    /**
     * Determine the current server status based on game state.
     *
     * @return The current server status
     */
    private ServerStatus determineServerStatus() {
        if (gameService.isGameInProgress()) {
            return ServerStatus.IN_GAME;
        } else if (lobbyService.getPlayerCount() > 0) {
            return ServerStatus.LOBBY;
        } else {
            return ServerStatus.LOBBY;
        }
    }

    /**
     * Determine the server URI to use for registration.
     * If management.server.uri is explicitly configured, use that.
     * Otherwise, auto-detect the server's IP address and construct the WebSocket URI.
     *
     * @return The server URI, or null if cannot be determined
     */
    private String determineServerUri() {
        // Use explicitly configured URI if available
        if (serverUri != null && !serverUri.trim().isEmpty()) {
            log.info("Using configured server URI: {}", serverUri);
            return serverUri;
        }

        // Auto-detect server IP and construct URI
        log.info("Auto-detecting server URI (IP and port)...");
        String ipAddress = detectServerIpAddress();

        if (ipAddress == null) {
            log.error("Failed to auto-detect server IP address");
            return null;
        }

        // Ensure websocket endpoint starts with /
        String endpoint = websocketEndpoint.startsWith("/")
            ? websocketEndpoint
            : "/" + websocketEndpoint;

        String autoDetectedUri = String.format("ws://%s:%d%s", ipAddress, serverPort, endpoint);
        log.info("Auto-detected server URI: {}", autoDetectedUri);
        return autoDetectedUri;
    }

    /**
     * Detect the server's IP address.
     * Prioritizes non-loopback, non-link-local addresses.
     * Falls back to localhost if no suitable address is found.
     *
     * @return The detected IP address, or null if detection fails
     */
    private String detectServerIpAddress() {
        try {
            // Try to find the best network interface
            InetAddress bestAddress = null;

            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface networkInterface = interfaces.nextElement();

                // Skip loopback and inactive interfaces
                if (networkInterface.isLoopback() || !networkInterface.isUp()) {
                    continue;
                }

                Enumeration<InetAddress> addresses = networkInterface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress address = addresses.nextElement();

                    // Skip IPv6 addresses for simplicity (can be enhanced if needed)
                    if (address.getAddress().length != 4) {
                        continue;
                    }

                    // Skip loopback and link-local addresses
                    if (address.isLoopbackAddress() || address.isLinkLocalAddress()) {
                        continue;
                    }

                    // Prefer site-local (private network) addresses
                    if (address.isSiteLocalAddress()) {
                        bestAddress = address;
                        // Continue looking for non-site-local (public) address
                    } else if (bestAddress == null || !bestAddress.isSiteLocalAddress()) {
                        // Prefer public addresses over private
                        bestAddress = address;
                    }
                }
            }

            if (bestAddress != null) {
                String ip = bestAddress.getHostAddress();
                log.info("Detected server IP address: {} ({})", ip,
                    bestAddress.isSiteLocalAddress() ? "private" : "public");
                return ip;
            }

            // Fallback to InetAddress.getLocalHost()
            log.warn("No suitable network interface found, using localhost fallback");
            InetAddress localhost = InetAddress.getLocalHost();
            String ip = localhost.getHostAddress();
            log.info("Using fallback IP address: {}", ip);
            return ip;

        } catch (SocketException | UnknownHostException e) {
            log.error("Failed to detect server IP address", e);
            return null;
        }
    }

    /**
     * Check if the server is currently registered with the management server.
     *
     * @return true if registered, false otherwise
     */
    public boolean isRegistered() {
        return registeredServerId != null;
    }

    /**
     * Get the registered server ID.
     *
     * @return The server ID, or null if not registered
     */
    public String getRegisteredServerId() {
        return registeredServerId;
    }
}

