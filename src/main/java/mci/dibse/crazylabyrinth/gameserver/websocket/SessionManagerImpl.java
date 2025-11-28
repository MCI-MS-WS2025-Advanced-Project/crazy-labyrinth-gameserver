package mci.dibse.crazylabyrinth.gameserver.websocket;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

/**
 * Implementation of SessionManager managing all active WebSocket sessions for connected clients.
 */
@Component
public class SessionManagerImpl implements SessionManager {

    private static final Logger log = LoggerFactory.getLogger(SessionManagerImpl.class);

    /**
     * Map of session ID to WebSocket session.
     */
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    /**
     * Map of player ID to session ID.
     */
    private final Map<String, String> playerToSession = new ConcurrentHashMap<>();

    @Override
    public void addSession(WebSocketSession session) {
        sessions.put(session.getId(), session);
        log.debug("Session added: {}", session.getId());
    }

    @Override
    public void removeSession(String sessionId) {
        sessions.remove(sessionId);
        playerToSession.entrySet().removeIf(entry -> entry.getValue().equals(sessionId));
        log.debug("Session removed: {}", sessionId);
    }

    @Override
    public void associatePlayerWithSession(String playerId, String sessionId) {
        playerToSession.put(playerId, sessionId);
        log.debug("Player {} associated with session {}", playerId, sessionId);
    }

    @Override
    public WebSocketSession getSessionByPlayerId(String playerId) {
        String sessionId = playerToSession.get(playerId);
        if (sessionId != null) {
            return sessions.get(sessionId);
        }
        return null;
    }

    @Override
    public WebSocketSession getSession(String sessionId) {
        return sessions.get(sessionId);
    }

    @Override
    public void sendToSession(String sessionId, String message) {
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

    @Override
    public void sendToPlayer(String playerId, String message) {
        String sessionId = playerToSession.get(playerId);
        if (sessionId != null) {
            sendToSession(sessionId, message);
        } else {
            log.warn("No session found for player: {}", playerId);
        }
    }

    @Override
    public void broadcast(String message) {
        log.debug("Broadcasting message to {} sessions", sessions.size());
        sessions.values()
                .forEach(
                        session -> {
                            if (session.isOpen()) {
                                try {
                                    session.sendMessage(new TextMessage(message));
                                } catch (IOException e) {
                                    log.error(
                                            "Error broadcasting to session {}", session.getId(), e);
                                }
                            }
                        });
    }

    @Override
    public String getPlayerIdBySessionId(String sessionId) {
        return playerToSession.entrySet().stream()
                .filter(entry -> entry.getValue().equals(sessionId))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
    }

    @Override
    public int getSessionCount() {
        return sessions.size();
    }
}
