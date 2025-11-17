package mci.dibse.crazylabyrinth.gameserver.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import mci.dibse.crazylabyrinth.gameserver.message.event.Event;
import mci.dibse.crazylabyrinth.gameserver.session.SessionManager;
import org.springframework.stereotype.Service;

/**
 * Service responsible for sending events to clients via WebSocket.
 */
@Service
public class MessageService {

    private static final Logger log = LoggerFactory.getLogger(MessageService.class);

    private final SessionManager sessionManager;
    private final ObjectMapper objectMapper;

    public MessageService(SessionManager sessionManager, ObjectMapper objectMapper) {
        this.sessionManager = sessionManager;
        this.objectMapper = objectMapper;
    }

    /**
     * Send an event to a specific player (unicast).
     *
     * @param playerId the player ID
     * @param event the event to send
     */
    public void sendToPlayer(String playerId, Event event) {
        try {
            String message = objectMapper.writeValueAsString(event);
            sessionManager.sendToPlayer(playerId, message);
            log.debug("Sent {} to player {}", event.getType(), playerId);
        } catch (Exception e) {
            log.error("Error sending event to player {}", playerId, e);
        }
    }

    /**
     * Send an event to a specific session (unicast).
     *
     * @param sessionId the session ID
     * @param event the event to send
     */
    public void sendToSession(String sessionId, Event event) {
        try {
            String message = objectMapper.writeValueAsString(event);
            sessionManager.sendToSession(sessionId, message);
            log.debug("Sent {} to session {}", event.getType(), sessionId);
        } catch (Exception e) {
            log.error("Error sending event to session {}", sessionId, e);
        }
    }

    /**
     * Broadcast an event to all connected clients.
     *
     * @param event the event to broadcast
     */
    public void broadcast(Event event) {
        try {
            String message = objectMapper.writeValueAsString(event);
            sessionManager.broadcast(message);
            log.debug("Broadcast {} to all clients", event.getType());
        } catch (Exception e) {
            log.error("Error broadcasting event", e);
        }
    }
}

