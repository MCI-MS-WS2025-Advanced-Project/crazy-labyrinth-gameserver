package mci.dibse.crazylabyrinth.gameserver.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import mci.dibse.crazylabyrinth.gameserver.message.command.Command;
import mci.dibse.crazylabyrinth.gameserver.message.event.ServerInfoEvent;
import mci.dibse.crazylabyrinth.gameserver.service.CommandHandlerService;
import mci.dibse.crazylabyrinth.gameserver.service.LobbyService;
import mci.dibse.crazylabyrinth.gameserver.service.MessageService;
import mci.dibse.crazylabyrinth.gameserver.session.SessionManager;
import org.springframework.beans.factory.annotation.Value;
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
    private final MessageService messageService;
    private final LobbyService lobbyService;
    private final ObjectMapper objectMapper;

    public GameWebSocketHandler(SessionManager sessionManager,
                               CommandHandlerService commandHandlerService,
                               MessageService messageService,
                               LobbyService lobbyService,
                               ObjectMapper objectMapper) {
        this.sessionManager = sessionManager;
        this.commandHandlerService = commandHandlerService;
        this.messageService = messageService;
        this.lobbyService = lobbyService;
        this.objectMapper = objectMapper;
    }

    @Value("${game.server.version}")
    private String serverVersion;

    @Value("${game.server.protocol-version}")
    private String protocolVersion;

    @Value("${game.server.motd}")
    private String motd;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        log.info("New WebSocket connection established: {}", session.getId());
        sessionManager.addSession(session);

        // Send server info to the newly connected client
        ServerInfoEvent serverInfo = new ServerInfoEvent(Instant.now().toString(), serverVersion,
                protocolVersion, motd);
        messageService.sendToSession(session.getId(), serverInfo);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message)
            throws Exception {
        String payload = message.getPayload();
        log.debug("Received message from {}: {}", session.getId(), payload);

        try {
            // Deserialize the command
            Command command = objectMapper.readValue(payload, Command.class);

            // Handle the command
            commandHandlerService.handleCommand(session.getId(), command);
        } catch (Exception e) {
            log.error("Error processing message from session {}: {}", session.getId(),
                    e.getMessage(), e);
            // Send error response to client
            session.sendMessage(
                    new TextMessage("{\"type\":\"ACTION_ERROR\",\"errorCode\":\"GENERAL\","
                            + "\"message\":\"Invalid message format\"}"));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status)
            throws Exception {
        log.info("WebSocket connection closed: {} with status: {}", session.getId(), status);

        // Get player ID from session
        String playerId = sessionManager.getPlayerIdBySessionId(session.getId());

        // Remove session
        sessionManager.removeSession(session.getId());

        // Remove player from lobby if exists
        if (playerId != null) {
            lobbyService.removePlayer(playerId);
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception)
            throws Exception {
        log.error("WebSocket transport error for session {}: {}", session.getId(),
                exception.getMessage(), exception);
    }
}

