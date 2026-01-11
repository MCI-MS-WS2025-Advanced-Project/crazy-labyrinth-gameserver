package mci.dibse.crazylabyrinth.gameserver.infrastructure.connection;

import jakarta.annotation.PreDestroy;
import mci.dibse.crazylabyrinth.gameserver.application.port.ConnectionTimeoutPort;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerContextService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.*;

/**
 * Service for managing connection-related timeouts.
 * <p>
 * Handles two types of timeouts:
 * <ul>
 *   <li><b>Authentication timeout:</b> New connections must send a CONNECT command within a
 *       configured time window, otherwise the connection is closed.</li>
 *   <li><b>Reconnection timeout:</b> Disconnected players have a window to reconnect;
 *       after expiry, their tokens are invalidated and they can no longer rejoin.</li>
 * </ul>
 * </p>
 * <p>
 * This is an infrastructure service handling connection management concerns.
 * Implements {@link ConnectionTimeoutPort} to expose reconnection timeout management
 * to the application layer.
 * </p>
 */
@Service
public class ConnectionTimeoutService implements ConnectionTimeoutPort {

    private static final Logger log = LoggerFactory.getLogger(ConnectionTimeoutService.class);

    /**
     * Executor for scheduling timeout tasks.
     */
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

    /**
     * Pending authentication timeouts by session ID.
     */
    private final Map<String, ScheduledFuture<?>> authTimeouts = new ConcurrentHashMap<>();

    /**
     * Pending reconnection timeouts by player ID.
     */
    private final Map<String, ScheduledFuture<?>> reconnectTimeouts = new ConcurrentHashMap<>();

    /**
     * Connection manager for closing connections.
     */
    private final WebSocketConnectionManager connectionManager;

    /**
     * Player context service for invalidating tokens.
     */
    private final PlayerContextService playerContextService;

    /**
     * Timeout in seconds for new connections to send CONNECT command.
     */
    private final long authTimeoutSeconds;

    /**
     * Timeout in seconds for disconnected players to reconnect.
     */
    private final long reconnectTimeoutSeconds;

    /**
     * Constructs the ConnectionTimeoutService with required dependencies.
     *
     * @param connectionManager      connection manager for closing connections
     * @param playerContextService   player context service for token management
     * @param authTimeoutSeconds     timeout for authentication in seconds
     * @param reconnectTimeoutSeconds timeout for reconnection in seconds
     */
    public ConnectionTimeoutService(
            WebSocketConnectionManager connectionManager,
            PlayerContextService playerContextService,
            @Value("${game.connection.auth-timeout.seconds}") long authTimeoutSeconds,
            @Value("${game.connection.reconnect-timeout.seconds}") long reconnectTimeoutSeconds) {
        this.connectionManager = connectionManager;
        this.playerContextService = playerContextService;
        this.authTimeoutSeconds = authTimeoutSeconds;
        this.reconnectTimeoutSeconds = reconnectTimeoutSeconds;

        log.info("ConnectionTimeoutService initialized with auth timeout: {}s, reconnect timeout: {}s",
                authTimeoutSeconds, reconnectTimeoutSeconds);
    }

    /**
     * Starts the authentication timeout for a new session.
     * <p>
     * If the session does not authenticate (send CONNECT) within the timeout,
     * the connection will be closed.
     * </p>
     *
     * @param sessionId the WebSocket session ID
     */
    public void startAuthTimeout(String sessionId) {
        ScheduledFuture<?> existingTimeout = authTimeouts.remove(sessionId);
        if (existingTimeout != null) {
            existingTimeout.cancel(false);
        }

        ScheduledFuture<?> timeout = scheduler.schedule(
                () -> handleAuthTimeout(sessionId),
                authTimeoutSeconds,
                TimeUnit.SECONDS
        );

        authTimeouts.put(sessionId, timeout);
        log.debug("Started auth timeout for session {} ({}s)", sessionId, authTimeoutSeconds);
    }

    /**
     * Cancels the authentication timeout for a session.
     * <p>
     * Called when a session successfully authenticates (sends CONNECT command).
     * </p>
     *
     * @param sessionId the WebSocket session ID
     */
    public void cancelAuthTimeout(String sessionId) {
        ScheduledFuture<?> timeout = authTimeouts.remove(sessionId);
        if (timeout != null) {
            timeout.cancel(false);
            log.debug("Cancelled auth timeout for session {}", sessionId);
        }
    }

    /**
     * Handles authentication timeout expiry.
     * Closes the connection if the session hasn't authenticated.
     *
     * @param sessionId the WebSocket session ID
     */
    private void handleAuthTimeout(String sessionId) {
        authTimeouts.remove(sessionId);

        String playerId = connectionManager.getPlayerId(sessionId);
        if (playerId == null) {
            log.info("Auth timeout expired for session {} - closing connection", sessionId);
            connectionManager.closeConnectionBySessionId(sessionId,
                    "Authentication timeout: CONNECT command not received within " + authTimeoutSeconds + " seconds");
        } else {
            log.debug("Auth timeout expired but session {} is already authenticated as player {}", sessionId, playerId);
        }
    }

    /**
     * Starts the reconnection timeout for a disconnected player.
     * <p>
     * If the player does not reconnect within the timeout, their token
     * is invalidated and they can no longer rejoin the game.
     * </p>
     *
     * @param playerId the player ID
     */
    @Override
    public void startReconnectTimeout(String playerId) {
        ScheduledFuture<?> existingTimeout = reconnectTimeouts.remove(playerId);
        if (existingTimeout != null) {
            existingTimeout.cancel(false);
        }

        ScheduledFuture<?> timeout = scheduler.schedule(
                () -> handleReconnectTimeout(playerId),
                reconnectTimeoutSeconds,
                TimeUnit.SECONDS
        );

        reconnectTimeouts.put(playerId, timeout);
        log.debug("Started reconnect timeout for player {} ({}s)", playerId, reconnectTimeoutSeconds);
    }

    /**
     * Cancels the reconnection timeout for a player.
     * <p>
     * Called when a player successfully reconnects.
     * </p>
     *
     * @param playerId the player ID
     */
    @Override
    public void cancelReconnectTimeout(String playerId) {
        ScheduledFuture<?> timeout = reconnectTimeouts.remove(playerId);
        if (timeout != null) {
            timeout.cancel(false);
            log.debug("Cancelled reconnect timeout for player {}", playerId);
        }
    }

    /**
     * Handles reconnection timeout expiry.
     * Invalidates the player's token so they can no longer reconnect.
     *
     * @param playerId the player ID
     */
    private void handleReconnectTimeout(String playerId) {
        reconnectTimeouts.remove(playerId);

        if (!playerContextService.isConnected(playerId)) {
            log.info("Reconnect timeout expired for player {} - invalidating token", playerId);
            playerContextService.invalidateTokenForPlayer(playerId);
        } else {
            log.debug("Reconnect timeout expired but player {} is already reconnected", playerId);
        }
    }

    /**
     * Cleans up a session's auth timeout when the connection is closed.
     *
     * @param sessionId the WebSocket session ID
     */
    public void cleanupSession(String sessionId) {
        ScheduledFuture<?> timeout = authTimeouts.remove(sessionId);
        if (timeout != null) {
            timeout.cancel(false);
            log.debug("Cleaned up auth timeout for closed session {}", sessionId);
        }
    }

    /**
     * Clears all timeouts (e.g., when game is reset).
     */
    @Override
    public void clearAllTimeouts() {
        authTimeouts.values().forEach(t -> t.cancel(false));
        authTimeouts.clear();

        reconnectTimeouts.values().forEach(t -> t.cancel(false));
        reconnectTimeouts.clear();

        log.debug("Cleared all connection timeouts");
    }

    /**
     * Shutdown hook to clean up the scheduler on application shutdown.
     */
    @PreDestroy
    public void shutdown() {
        log.info("Shutting down ConnectionTimeoutService");
        clearAllTimeouts();
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Gets the configured authentication timeout in seconds.
     *
     * @return auth timeout in seconds
     */
    public long getAuthTimeoutSeconds() {
        return authTimeoutSeconds;
    }

    /**
     * Gets the configured reconnection timeout in seconds.
     *
     * @return reconnect timeout in seconds
     */
    public long getReconnectTimeoutSeconds() {
        return reconnectTimeoutSeconds;
    }
}

