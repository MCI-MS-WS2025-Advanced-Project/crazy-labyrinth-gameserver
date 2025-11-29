package mci.dibse.crazylabyrinth.gameserver.idea.infrastructure.websocket;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * INFRASTRUCTURE
 * Manages raw WebSocket sessions.
 * Acts as the bridge between "Player IDs" and "Network Connections".
 */
@Component
public class SessionManager {

    // Map<SessionID, WebSocketSession>
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    // Map<PlayerID, SessionID> (Reverse lookup for sending messages to specific players)
    private final Map<String, String> playerSessionMap = new ConcurrentHashMap<>();

    public void addSession(WebSocketSession session) {
        sessions.put(session.getId(), session);
    }

    public void removeSession(String sessionId) {
        sessions.remove(sessionId);
        // Also remove from player map if it exists
        playerSessionMap.values().removeIf(val -> val.equals(sessionId));
    }

    /**
     * Binds a Player ID (from the Game Logic) to a WebSocket Session.
     * Call this after a successful CONNECT command.
     */
    public void registerPlayerSession(String playerId, String sessionId) {
        playerSessionMap.put(playerId, sessionId);
    }

    public String getPlayerId(String sessionId) {
        return playerSessionMap.entrySet().stream()
                .filter(entry -> entry.getValue().equals(sessionId))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
    }

    public WebSocketSession getSessionByPlayerId(String playerId) {
        String sessionId = playerSessionMap.get(playerId);
        if (sessionId == null) return null;
        return sessions.get(sessionId);
    }

    public void broadcast(String message) {
        sessions.values().forEach(session -> sendToSession(session, message));
    }

    public void sendToPlayer(String playerId, String message) {
        WebSocketSession session = getSessionByPlayerId(playerId);
        if (session != null) {
            sendToSession(session, message);
        }
    }

    private void sendToSession(WebSocketSession session, String message) {
        try {
            if (session.isOpen()) {
                session.sendMessage(new org.springframework.web.socket.TextMessage(message));
            }
        } catch (IOException e) {
            // Log error, maybe remove session
        }
    }
}