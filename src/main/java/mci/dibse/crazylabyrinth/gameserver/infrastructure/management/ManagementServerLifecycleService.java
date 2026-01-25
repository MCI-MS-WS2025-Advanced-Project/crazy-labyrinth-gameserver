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
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Service for managing the game server's lifecycle with the management server.
 * <p>
 * Handles server registration on startup, periodic heartbeat updates to indicate
 * availability, and graceful deregistration on shutdown.
 * <strong>Includes self-healing logic:</strong> re-registers automatically if the
 * connection is lost or the management server restarts.
 * </p>
 */
@Service
public class ManagementServerLifecycleService {

    /**
     * Logger instance for logging lifecycle events.
     */
    private static final Logger log = LoggerFactory.getLogger(ManagementServerLifecycleService.class);

    /**
     * Interval in seconds for retrying registration in case of failure.
     */
    private static final long RECOVERY_INTERVAL_SECONDS = 15L;

    /**
     * Client for interacting with the management server.
     */
    private final ManagementServerClient managementServerClient;

    /**
     * Repository for accessing game data.
     */
    private final GameRepositoryPort gameRepository;

    /**
     * Name of the server.
     */
    private final String serverName;

    /**
     * URI of the server.
     */
    private final String serverUri;

    /**
     * Port number for the server's WebSocket endpoint.
     */
    private final int serverPort;

    /**
     * WebSocket endpoint for the server.
     */
    private final String websocketEndpoint;

    /**
     * Maximum number of players allowed in the game lobby.
     */
    private final int maxPlayers;

    /**
     * Interval in seconds for sending heartbeat updates.
     */
    private final long heartbeatIntervalSeconds;

    /**
     * Flag indicating whether the server should auto-register on startup.
     */
    private final boolean autoRegister;

    /**
     * Service for detecting the server's public IP address.
     */
    private final PublicIpDetectionService publicIpDetectionService;

    /**
     * Flag indicating whether to use public IP detection (true) or local IP detection (false).
     */
    private final boolean usePublicIp;

    /**
     * ID of the server registered with the management server.
     */
    @Getter
    private String registeredServerId;

    /**
     * Scheduler for managing lifecycle tasks.
     */
    private final ScheduledExecutorService scheduler;

    /**
     * Current scheduled task for registration or heartbeat.
     */
    private ScheduledFuture<?> currentTask;

    /**
     * Atomic flag indicating whether the lifecycle process is running.
     */
    private final AtomicBoolean isRunning = new AtomicBoolean(false);

    /**
     * Initializes the ManagementServerLifecycleService with required dependencies and configuration.
     *
     * @param managementServerClient Client for interacting with the management server.
     * @param gameRepository Repository for accessing game data.
     * @param publicIpDetectionService Service for detecting the server's public IP address.
     * @param serverName Name of the server.
     * @param serverUri URI of the server.
     * @param serverPort Port number for the server's WebSocket endpoint.
     * @param websocketEndpoint WebSocket endpoint for the server.
     * @param maxPlayers Maximum number of players allowed in the game lobby.
     * @param heartbeatIntervalSeconds Interval in seconds for sending heartbeat updates.
     * @param autoRegister Flag indicating whether the server should auto-register on startup.
     * @param usePublicIp Flag indicating whether to use public IP detection or local IP detection.
     */
    public ManagementServerLifecycleService(
            ManagementServerClient managementServerClient,
            GameRepositoryPort gameRepository,
            PublicIpDetectionService publicIpDetectionService,
            @Value("${management.server.name}") String serverName,
            @Value("${management.server.uri}") String serverUri,
            @Value("${game.server.websocket.port}") int serverPort,
            @Value("${game.server.websocket.endpoint}") String websocketEndpoint,
            @Value("${game.lobby.max-players}") int maxPlayers,
            @Value("${management.server.heartbeat.interval.seconds}") long heartbeatIntervalSeconds,
            @Value("${management.server.auto-register}") boolean autoRegister,
            @Value("${management.server.use-public-ip}") boolean usePublicIp) {
        this.managementServerClient = managementServerClient;
        this.gameRepository = gameRepository;
        this.publicIpDetectionService = publicIpDetectionService;
        this.serverName = serverName;
        this.serverUri = serverUri;
        this.serverPort = serverPort;
        this.websocketEndpoint = websocketEndpoint;
        this.maxPlayers = maxPlayers;
        this.heartbeatIntervalSeconds = heartbeatIntervalSeconds;
        this.autoRegister = autoRegister;
        this.usePublicIp = usePublicIp;

        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r, "mgmt-lifecycle-worker");
            thread.setDaemon(true);
            return thread;
        });
    }

    /**
     * Handles the application ready event to start the registration process if auto-registration is enabled.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        if (autoRegister && managementServerClient.isConfigured()) {
            log.info("Auto-registration enabled. Starting registration process...");
            startRegistrationLoop();
        } else {
            log.info("Auto-registration disabled or client not configured.");
        }
    }

    /**
     * Shuts down the lifecycle process, unregistering the server and stopping the scheduler.
     */
    @PreDestroy
    public void shutdown() {
        isRunning.set(false);
        unregister();

        if (scheduler != null) {
            scheduler.shutdownNow();
        }
    }

    /**
     * Starts the registration loop, attempting registration immediately and retrying at fixed intervals.
     */
    private synchronized void startRegistrationLoop() {
        if (currentTask != null && !currentTask.isDone()) {
            currentTask.cancel(false);
        }

        isRunning.set(true);
        this.registeredServerId = null;

        log.info("Entering REGISTRATION mode. Attempting to register every {} seconds.", RECOVERY_INTERVAL_SECONDS);

        currentTask = scheduler.scheduleWithFixedDelay(
                this::tryRegister,
                0,
                RECOVERY_INTERVAL_SECONDS,
                TimeUnit.SECONDS
        );
    }

    /**
     * Starts the heartbeat loop, sending periodic updates to the management server.
     * Falls back to the registration loop if a heartbeat fails.
     */
    private synchronized void startHeartbeatLoop() {
        if (currentTask != null && !currentTask.isDone()) {
            currentTask.cancel(false);
        }

        log.info("Entering HEARTBEAT mode. Sending updates every {} seconds.", heartbeatIntervalSeconds);

        currentTask = scheduler.scheduleAtFixedRate(
                this::sendHeartbeat,
                heartbeatIntervalSeconds,
                heartbeatIntervalSeconds,
                TimeUnit.SECONDS
        );
    }

    /**
     * Attempts to register the server with the management server.
     */
    private void tryRegister() {
        if (!isRunning.get())
            return;

        try {
            String uri = determineServerUri();
            if (uri == null)
                return;

            GameServerRegistration registration = new GameServerRegistration(serverName, uri, maxPlayers);
            GameServerResponse response = managementServerClient.registerServer(registration);

            if (response != null && response.getId() != null) {
                this.registeredServerId = response.getId();
                log.info("Registration SUCCESS. Server ID: {}", registeredServerId);

                startHeartbeatLoop();
            } else {
                log.warn("Registration failed (Management Server returned invalid response). Retrying in {}s...", RECOVERY_INTERVAL_SECONDS);
            }
        } catch (Exception e) {
            log.warn("Registration attempt failed: {}. Retrying in {}s...", e, RECOVERY_INTERVAL_SECONDS);
        }
    }

    /**
     * Sends a heartbeat update to the management server.
     * Falls back to the registration loop if the heartbeat fails.
     */
    private void sendHeartbeat() {
        if (!isRunning.get() || registeredServerId == null)
            return;

        try {
            Game game = gameRepository.getGame();
            int currentPlayers = (game != null) ? game.getPlayers().size() : 0;
            boolean gameInProgress = game != null && game.getStatus() == GameStatus.IN_PROGRESS;
            ServerStatus status = gameInProgress ? ServerStatus.IN_GAME : ServerStatus.LOBBY;

            GameServerUpdate update = new GameServerUpdate(currentPlayers, status);
            boolean success = managementServerClient.updateServer(registeredServerId, update);

            if (success) {
                log.debug("Heartbeat sent. Players: {}, Status: {}", currentPlayers, status);
            } else {
                log.warn("Heartbeat rejected (404/Unknown ID). Re-registering...");
                startRegistrationLoop();
            }
        } catch (Exception e) {
            log.warn("Heartbeat failed: {}. Switching to recovery mode...", e.toString());
            startRegistrationLoop();
        }
    }

    /**
     * Unregisters the server from the management server.
     */
    public void unregister() {
        if (registeredServerId != null) {
            try {
                managementServerClient.unregisterServer(registeredServerId);
                log.info("Unregistered successfully.");
            } catch (Exception e) {
                log.warn("Failed to unregister: {}", e.toString());
            }
            registeredServerId = null;
        }
    }

    /**
     * Checks if the server is currently registered with the management server.
     *
     * @return {@code true} if the server is registered, {@code false} otherwise.
     */
    public boolean isRegistered() {
        return registeredServerId != null;
    }

    /**
     * Determines the URI of the server for registration purposes.
     *
     * @return The server URI, or {@code null} if it cannot be determined.
     */
    private String determineServerUri() {
        if (serverUri != null && !serverUri.trim().isEmpty()) {
            return serverUri;
        }
        String ipAddress = detectServerIpAddress();
        if (ipAddress == null)
            return null;

        String endpoint = websocketEndpoint.startsWith("/") ? websocketEndpoint : "/" + websocketEndpoint;
        return String.format("ws://%s:%d%s", ipAddress, serverPort, endpoint);
    }

    /**
     * Detects the IP address of the server for registration purposes.
     * <p>
     * If {@code usePublicIp} is enabled, attempts to detect the public IP using external services.
     * Otherwise, detects the local network IP address.
     * </p>
     *
     * @return The detected IP address, or {@code null} if it cannot be determined.
     */
    private String detectServerIpAddress() {
        if (usePublicIp) {
            log.debug("Public IP detection enabled. Attempting to detect public IP...");
            String publicIp = publicIpDetectionService.detectPublicIp();
            if (publicIp != null) {
                log.info("Using public IP: {}", publicIp);
                return publicIp;
            } else {
                log.warn("Failed to detect public IP. Falling back to local IP detection.");
            }
        }

        // Fall back to local IP detection
        return detectLocalIpAddress();
    }

    /**
     * Detects the local network IP address of the server.
     *
     * @return The detected local IP address, or {@code null} if it cannot be determined.
     */
    private String detectLocalIpAddress() {
        try {
            InetAddress bestAddress = null;
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface networkInterface = interfaces.nextElement();
                if (networkInterface.isLoopback() || !networkInterface.isUp())
                    continue;

                Enumeration<InetAddress> addresses = networkInterface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress address = addresses.nextElement();
                    if (address.getAddress().length != 4)
                        continue;
                    if (address.isLoopbackAddress() || address.isLinkLocalAddress())
                        continue;
                    if (address.isSiteLocalAddress()) {
                        bestAddress = address;
                    } else if (bestAddress == null || !bestAddress.isSiteLocalAddress()) {
                        bestAddress = address;
                    }
                }
            }
            if (bestAddress != null)
                return bestAddress.getHostAddress();

            return InetAddress.getLocalHost().getHostAddress();
        } catch (SocketException | UnknownHostException e) {
            log.warn("Failed to detect local IP: {}", e.getMessage());
            return null;
        }
    }
}