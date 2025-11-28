package mci.dibse.crazylabyrinth.gameserver.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import mci.dibse.crazylabyrinth.gameserver.message.command.Command;
import mci.dibse.crazylabyrinth.gameserver.message.event.ActionErrorEvent;
import mci.dibse.crazylabyrinth.gameserver.model.enums.ErrorCode;
import mci.dibse.crazylabyrinth.gameserver.service.CommandHandlerService;
import mci.dibse.crazylabyrinth.gameserver.service.ConnectionLifecycleService;
import mci.dibse.crazylabyrinth.gameserver.service.EventMessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

/**
 * WebSocket handler for game connections.
 */
@Component
public class GameWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(GameWebSocketHandler.class);

    private final SessionManager sessionManager;
    private final CommandHandlerService commandHandlerService;
    private final EventMessageService messageService;
    private final ConnectionLifecycleService connectionLifecycleService;
    private final ObjectMapper objectMapper;

    public GameWebSocketHandler(
            SessionManager sessionManager,
            CommandHandlerService commandHandlerService,
            EventMessageService messageService,
            ConnectionLifecycleService connectionLifecycleService,
            ObjectMapper objectMapper) {
        this.sessionManager = sessionManager;
        this.commandHandlerService = commandHandlerService;
        this.messageService = messageService;
        this.connectionLifecycleService = connectionLifecycleService;
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        log.info("New WebSocket connection established: {}", session.getId());
        sessionManager.addSession(session);
        connectionLifecycleService.handleConnectionEstablished(session.getId());
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        log.debug("Received message from {}: {}", session.getId(), payload);

        try {
            Command command = objectMapper.readValue(payload, Command.class);
            commandHandlerService.handleCommand(session.getId(), command);
        } catch (Exception e) {
            log.error(
                    "Error processing message from session {}: {}",
                    session.getId(),
                    e.getMessage(),
                    e);
            messageService.sendEventToSession(
                    session.getId(),
                    new ActionErrorEvent(ErrorCode.GENERAL, "Invalid message format"));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status)
            throws Exception {
        log.info("WebSocket connection closed: {} with status: {}", session.getId(), status);
        connectionLifecycleService.handleDisconnection(session.getId());
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception)
            throws Exception {
        log.error(
                "WebSocket transport error for session {}: {}",
                session.getId(),
                exception.getMessage(),
                exception);
    }
}
