package mci.dibse.crazylabyrinth.gameserver.infrastructure.connection;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages WebSocket connections and player-session associations for the game server.
 * <p>
 * Provides methods to add/remove connections, bind player IDs to sessions, broadcast messages,
 * and send messages to specific players. Acts as the bridge between player IDs and network connections.
 * Pure infrastructure concern - provides low-level connection management for adapters.
 * </p>
 */
@Component
public class WebSocketConnectionManager {

    /** Logger for connection management events and errors. */
    private static final Logger log = LoggerFactory.getLogger(WebSocketConnectionManager.class);

    /** Stores active WebSocket sessions by session ID. */
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    /** Maps player IDs to session IDs for reverse lookup. */
    private final Map<String, String> playerSessionMap = new ConcurrentHashMap<>();

    /**
     * Adds a new WebSocket session to the manager.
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
     * Broadcasts a message to all active WebSocket sessions asynchronously.
     * Uses parallel stream to avoid blocking on slow clients.
     * @param message the message to broadcast
     */
    public void broadcast(String message) {
        // Use parallel stream for better performance with multiple sessions
        sessions.values().parallelStream()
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
}

