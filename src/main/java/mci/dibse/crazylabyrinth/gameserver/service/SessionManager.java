package mci.dibse.crazylabyrinth.gameserver.service;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

/**
 * Manages all active WebSocket sessions for connected clients.
 */
@Component
public class SessionManager {

    private static final Logger log = LoggerFactory.getLogger(SessionManager.class);

    /**
     * Map of session ID to WebSocket session.
     */
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    /**
     * Map of player ID to session ID.
     */
    private final Map<String, String> playerToSession = new ConcurrentHashMap<>();

    /**
     * Register a new WebSocket session.
     *
     * @param session the WebSocket session to register
     */
    public void addSession(WebSocketSession session) {
        sessions.put(session.getId(), session);
        log.debug("Session added: {}", session.getId());
    }

    /**
     * Remove a WebSocket session.
     *
     * @param sessionId the session ID to remove
     */
    public void removeSession(String sessionId) {
        sessions.remove(sessionId);
        playerToSession.entrySet().removeIf(entry -> entry.getValue().equals(sessionId));
        log.debug("Session removed: {}", sessionId);
    }

    /**
     * Associate a player ID with a session ID.
     *
     * @param playerId the player ID
     * @param sessionId the session ID
     */
    public void associatePlayerWithSession(String playerId, String sessionId) {
        playerToSession.put(playerId, sessionId);
        log.debug("Player {} associated with session {}", playerId, sessionId);
    }

    /**
     * Get the session for a specific player.
     *
     * @param playerId the player ID
     * @return the WebSocket session, or null if not found
     */
    public WebSocketSession getSessionByPlayerId(String playerId) {
        String sessionId = playerToSession.get(playerId);
        if (sessionId != null) {
            return sessions.get(sessionId);
        }
        return null;
    }

    /**
     * Get a session by session ID.
     *
     * @param sessionId the session ID
     * @return the WebSocket session, or null if not found
     */
    public WebSocketSession getSession(String sessionId) {
        return sessions.get(sessionId);
    }

    /**
     * Send a message to a specific session.
     * Package-private - only MessageService should send messages.
     *
     * @param sessionId the session ID
     * @param message the message to send
     */
    void sendToSession(String sessionId, String message) {
        WebSocketSession session = sessions.get(sessionId);
        if (session != null && session.isOpen()) {
            try {
                session.sendMessage(new TextMessage(message));
                log.debug("Message sent to session {}: {}", sessionId, message);
            } catch (IOException e) {
                log.error("Error sending message to session {}", sessionId, e);
            }
        }
    }

    /**
     * Send a message to a specific player.
     * Package-private - only MessageService should send messages.
     *
     * @param playerId the player ID
     * @param message the message to send
     */
    void sendToPlayer(String playerId, String message) {
        String sessionId = playerToSession.get(playerId);
        if (sessionId != null) {
            sendToSession(sessionId, message);
        } else {
            log.warn("No session found for player: {}", playerId);
        }
    }

    /**
     * Broadcast a message to all connected sessions.
     * Package-private - only MessageService should send messages.
     *
     * @param message the message to broadcast
     */
    void broadcast(String message) {
        log.debug("Broadcasting message to {} sessions", sessions.size());
        sessions.values().forEach(session -> {
            if (session.isOpen()) {
                try {
                    session.sendMessage(new TextMessage(message));
                } catch (IOException e) {
                    log.error("Error broadcasting to session {}", session.getId(), e);
                }
            }
        });
    }

    /**
     * Get the player ID associated with a session.
     *
     * @param sessionId the session ID
     * @return the player ID, or null if not found
     */
    public String getPlayerIdBySessionId(String sessionId) {
        return playerToSession.entrySet().stream()
                .filter(entry -> entry.getValue().equals(sessionId))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
    }

    /**
     * Get the number of active sessions.
     *
     * @return the number of active sessions
     */
    public int getSessionCount() {
        return sessions.size();
    }
}