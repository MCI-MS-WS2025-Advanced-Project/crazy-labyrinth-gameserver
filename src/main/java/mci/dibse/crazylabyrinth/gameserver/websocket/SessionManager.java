package mci.dibse.crazylabyrinth.gameserver.websocket;

import org.springframework.web.socket.WebSocketSession;

/**
 * Manages all active WebSocket sessions for connected clients.
 */
public interface SessionManager {

    /**
     * Register a new WebSocket session.
     *
     * @param session the WebSocket session to register
     */
    void addSession(WebSocketSession session);

    /**
     * Remove a WebSocket session.
     *
     * @param sessionId the session ID to remove
     */
    void removeSession(String sessionId);

    /**
     * Associate a player ID with a session ID.
     *
     * @param playerId the player ID
     * @param sessionId the session ID
     */
    void associatePlayerWithSession(String playerId, String sessionId);

    /**
     * Get the session for a specific player.
     *
     * @param playerId the player ID
     * @return the WebSocket session, or null if not found
     */
    WebSocketSession getSessionByPlayerId(String playerId);

    /**
     * Get a session by session ID.
     *
     * @param sessionId the session ID
     * @return the WebSocket session, or null if not found
     */
    WebSocketSession getSession(String sessionId);

    /**
     * Send a message to a specific session.
     * Package-private - only MessageService should send messages.
     *
     * @param sessionId the session ID
     * @param message the message to send
     */
    void sendToSession(String sessionId, String message);

    /**
     * Send a message to a specific player.
     * Package-private - only MessageService should send messages.
     *
     * @param playerId the player ID
     * @param message the message to send
     */
    void sendToPlayer(String playerId, String message);

    /**
     * Broadcast a message to all connected sessions.
     * Package-private - only MessageService should send messages.
     *
     * @param message the message to broadcast
     */
    void broadcast(String message);

    /**
     * Get the player ID associated with a session.
     *
     * @param sessionId the session ID
     * @return the player ID, or null if not found
     */
    String getPlayerIdBySessionId(String sessionId);

    /**
     * Get the number of active sessions.
     *
     * @return the number of active sessions
     */
    int getSessionCount();
}
