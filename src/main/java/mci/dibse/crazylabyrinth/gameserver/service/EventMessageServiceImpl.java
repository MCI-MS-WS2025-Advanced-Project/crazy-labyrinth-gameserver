package mci.dibse.crazylabyrinth.gameserver.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import mci.dibse.crazylabyrinth.gameserver.websocket.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import mci.dibse.crazylabyrinth.gameserver.message.event.Event;
import org.springframework.stereotype.Service;

/**
 * Implementation of MessageService responsible for sending events to clients via WebSocket.
 */
@Service
public class EventMessageServiceImpl implements EventMessageService {

    private static final Logger log = LoggerFactory.getLogger(EventMessageServiceImpl.class);

    private final SessionManager sessionManager;
    private final ObjectMapper objectMapper;

    public EventMessageServiceImpl(SessionManager sessionManager, ObjectMapper objectMapper) {
        this.sessionManager = sessionManager;
        this.objectMapper = objectMapper;
    }

    @Override
    public void sendEventToPlayer(String playerId, Event event) {
        try {
            String message = objectMapper.writeValueAsString(event);
            sessionManager.sendToPlayer(playerId, message);
            log.debug("Sent {} to player {}", event.getType(), playerId);
        } catch (Exception e) {
            log.error("Error sending event to player {}", playerId, e);
        }
    }

    @Override
    public void sendEventToSession(String sessionId, Event event) {
        try {
            String message = objectMapper.writeValueAsString(event);
            sessionManager.sendToSession(sessionId, message);
            log.debug("Sent {} to session {}", event.getType(), sessionId);
        } catch (Exception e) {
            log.error("Error sending event to session {}", sessionId, e);
        }
    }

    @Override
    public void broadcastEvent(Event event) {
        try {
            String message = objectMapper.writeValueAsString(event);
            sessionManager.broadcast(message);
            log.debug("Broadcast {} to all clients", event.getType());
        } catch (Exception e) {
            log.error("Error broadcasting event", e);
        }
    }
}

