package mci.dibse.crazylabyrinth.gameserver.infrastructure.connection;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages WebSocket connections and player-session associations for the game server.
 * <p>
 * Provides thread-safe methods to add/remove connections, bind player IDs to sessions,
 * broadcast messages, and send messages to specific players. Serves as the bridge between
 * application layer player IDs and the underlying WebSocket infrastructure.
 * </p>
 * <p>
 * This is a low-level infrastructure component handling pure connection management concerns.
 * </p>
 */
@Component
public class WebSocketConnectionManager {

    /**
     * Logger for connection management events and error conditions.
     */
    private static final Logger log = LoggerFactory.getLogger(WebSocketConnectionManager.class);

    /**
     * Thread-safe map storing all active WebSocket sessions indexed by session ID.
     */
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    /**
     * Thread-safe map mapping player IDs to their associated session IDs for reverse lookup.
     */
    private final Map<String, String> playerSessionMap = new ConcurrentHashMap<>();

    /**
     * Adds a new WebSocket session to the connection manager.
     * <p>
     * Called when a new WebSocket connection is established but before the player
     * has identified themselves.
     * </p>
     * @param session the WebSocketSession to add
     */
    public void addSession(WebSocketSession session) {
        sessions.put(session.getId(), session);
    }

    /**
     * Removes a WebSocket session by its session ID and updates player-session mapping.
     * @param sessionId the ID of the session to remove
     */
    public void removeSession(String sessionId) {
        sessions.remove(sessionId);
        playerSessionMap.values().removeIf(val -> val.equals(sessionId));
    }

    /**
     * Binds a player ID to a WebSocket session ID after a successful connection.
     * @param playerId the player ID
     * @param sessionId the session ID
     */
    public void registerPlayerSession(String playerId, String sessionId) {
        playerSessionMap.put(playerId, sessionId);
    }

    /**
     * Removes the player-session association for cleanup (e.g., on connection failure).
     * @param playerId the player ID to unregister
     */
    public void unregisterPlayerSession(String playerId) {
        playerSessionMap.remove(playerId);
    }

    /**
     * Retrieves the player ID associated with a given session ID.
     * @param sessionId the session ID
     * @return the player ID, or null if not found
     */
    public String getPlayerId(String sessionId) {
        return playerSessionMap.entrySet().stream()
                .filter(entry -> entry.getValue().equals(sessionId))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
    }

    /**
     * Retrieves the WebSocket session associated with a given player ID.
     * @param playerId the player ID
     * @return the WebSocketSession, or null if not found
     */
    public WebSocketSession getSessionByPlayerId(String playerId) {
        String sessionId = playerSessionMap.get(playerId);
        if (sessionId == null) return null;
        return sessions.get(sessionId);
    }

    /**
     * Broadcasts a message to all authenticated WebSocket sessions (players who have completed CONNECT handshake).
     * Only sends to players present in playerSessionMap to prevent unauthenticated clients from receiving broadcasts.
     * Uses parallel stream to avoid blocking on slow clients.
     * @param message the message to broadcast
     */
    public void broadcast(String message) {
        // Only broadcast to authenticated players (those in playerSessionMap)
        playerSessionMap.values().parallelStream()
            .map(sessions::get)
            .filter(Objects::nonNull)
            .forEach(session -> sendToSession(session, message));
    }

    /**
     * Sends a message to a specific player by their player ID.
     * @param playerId the player ID
     * @param message the message to send
     */
    public void sendToPlayer(String playerId, String message) {
        WebSocketSession session = getSessionByPlayerId(playerId);
        if (session != null) {
            sendToSession(session, message);
        } else {
            // Session not found - player may have disconnected
            log.debug("Cannot send message to player {}: session not found", playerId);
        }
    }

    /**
     * Sends a message to a specific WebSocket session by session ID.
     * This method is used for sending messages to unauthenticated sessions (e.g., server info, errors).
     * @param sessionId the session ID
     * @param message the message to send
     */
    public void sendToSessionById(String sessionId, String message) {
        WebSocketSession session = sessions.get(sessionId);
        if (session != null) {
            sendToSession(session, message);
        } else {
            log.debug("Cannot send message to session {}: session not found", sessionId);
        }
    }

    /**
     * Sends a message to a specific WebSocket session.
     * Includes better error handling and logging.
     * @param session the WebSocketSession
     * @param message the message to send
     */
    private void sendToSession(WebSocketSession session, String message) {
        try {
            if (session.isOpen()) {
                session.sendMessage(new TextMessage(message));
            } else {
                log.debug("Attempted to send to closed session: {}", session.getId());
            }
        } catch (IOException e) {
            log.warn("Failed to send message to session {}: {}", session.getId(), e.getMessage());
            // Session is likely dead, consider it for removal
            sessions.remove(session.getId());
        }
    }

    /**
     * Closes the connection for a specific player.
     * @param playerId the player ID
     * @param reason the reason for closing the connection
     */
    public void closeConnection(String playerId, String reason) {
        WebSocketSession session = getSessionByPlayerId(playerId);
        if (session != null && session.isOpen()) {
            try {
                session.close(CloseStatus.POLICY_VIOLATION.withReason(reason));
            } catch (IOException e) {
                log.error("Failed to close connection for player {}: {}", playerId, e.getMessage());
            }
        }
    }

    public void closeConnectionBySessionId(String sessionId, String reason) {
        WebSocketSession session = sessions.get(sessionId);
        if (session != null && session.isOpen()) {
            try {
                session.close(CloseStatus.POLICY_VIOLATION.withReason(reason));
            } catch (IOException e) {
                log.error("Failed to close connection for session {}: {}", sessionId, e.getMessage());
            }
        }
    }
}