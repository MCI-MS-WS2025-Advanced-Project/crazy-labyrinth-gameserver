package mci.dibse.crazylabyrinth.gameserver.idea.presentation;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.command.*;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event.ActionErrorEvent;
import mci.dibse.crazylabyrinth.gameserver.idea.application.service.GameplayService;
import mci.dibse.crazylabyrinth.gameserver.idea.application.service.LobbyService;
import mci.dibse.crazylabyrinth.gameserver.idea.application.service.NotificationService;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.exception.GameDomainException;
import mci.dibse.crazylabyrinth.gameserver.idea.infrastructure.websocket.SessionManager;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.CommandType;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.ErrorCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

/**
 * PRESENTATION LAYER
 * The Entry Point. Receives Raw JSON, deserializes it, and calls the Application Layer.
 * Handles translation of Domain Exceptions into API Error Events.
 */
@Component
public class GameWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(GameWebSocketHandler.class);

    private final SessionManager sessionManager;
    private final NotificationService notificationService;
    private final GameplayService gameplayService;
    private final LobbyService lobbyService;
    private final ObjectMapper objectMapper;

    public GameWebSocketHandler(SessionManager sessionManager,
                                NotificationService notificationService,
                                GameplayService gameplayService,
                                LobbyService lobbyService,
                                ObjectMapper objectMapper) {
        this.sessionManager = sessionManager;
        this.notificationService = notificationService;
        this.gameplayService = gameplayService;
        this.lobbyService = lobbyService;
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessionManager.addSession(session);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String playerId = sessionManager.getPlayerId(session.getId());
        sessionManager.removeSession(session.getId());

        if (playerId != null) {
            lobbyService.handleDisconnect(playerId);
            gameplayService.handleTurnTimeout(playerId); // Treat disconnect as timeout
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        try {
            String payload = message.getPayload();
            JsonNode rootNode = objectMapper.readTree(payload);

            if (!rootNode.has("type")) {
                throw new IllegalArgumentException("Missing 'type' field");
            }

            CommandType type = CommandType.valueOf(rootNode.get("type").asText());

            if (type == CommandType.CONNECT) {
                handleConnect(session, rootNode);
            } else {
                handleGameplayCommand(session, type, rootNode);
            }

        } catch (IllegalArgumentException e) {
            log.warn("Invalid message structure from session {}: {}", session.getId(), e.getMessage());
            sendError(session, ErrorCode.GENERAL, "Invalid command structure: " + e.getMessage());
        } catch (Exception e) {
            log.error("Error handling message from session {}", session.getId(), e);
            sendError(session, ErrorCode.GENERAL, "Internal Server Error");
        }
    }

    private void handleConnect(WebSocketSession session, JsonNode node) throws Exception {
        try {
            ConnectCommand cmd = objectMapper.treeToValue(node, ConnectCommand.class);
            String playerId = lobbyService.handleConnect(cmd);

            sessionManager.registerPlayerSession(playerId, session.getId());
            notificationService.sendConnectAck(playerId);

        } catch (IllegalStateException e) {
            // e.g. "Game is already in progress"
            sendError(session, ErrorCode.GENERAL, e.getMessage());
        }
    }

    private void handleGameplayCommand(WebSocketSession session, CommandType type, JsonNode node) {
        String playerId = sessionManager.getPlayerId(session.getId());
        if (playerId == null) {
            sendError(session, ErrorCode.GENERAL, "Not authenticated. Send CONNECT first.");
            return;
        }

        try {
            switch (type) {
                case START_GAME -> gameplayService.startGame(playerId, objectMapper.treeToValue(node, StartGameCommand.class));
                case PUSH_TILE -> gameplayService.pushTile(playerId, objectMapper.treeToValue(node, PushTileCommand.class));
                case MOVE_PAWN -> gameplayService.movePawn(playerId, objectMapper.treeToValue(node, MovePawnCommand.class));
                case TOGGLE_AI -> gameplayService.toggleAi(playerId, objectMapper.treeToValue(node, ToggleAICommand.class).isEnabled());

                case USE_BEAM -> gameplayService.useBeamBonus(playerId, objectMapper.treeToValue(node, UseBeamCommand.class));
                case USE_SWAP -> gameplayService.useSwapBonus(playerId, objectMapper.treeToValue(node, UseSwapCommand.class).getTargetPlayerId());
                case USE_PUSH_FIXED -> gameplayService.usePushFixedBonus(playerId, objectMapper.treeToValue(node, UsePushFixedCommand.class));
                case USE_PUSH_TWICE -> gameplayService.usePushTwiceBonus(playerId);

                default -> throw new IllegalArgumentException("Unknown command: " + type);
            }

        } catch (JsonProcessingException e) {
            log.error("JSON Error for player {}", playerId, e);
            sendError(session, ErrorCode.GENERAL, "Invalid JSON format for command");

        } catch (GameDomainException.InvalidMoveException e) {
            log.warn("Invalid Move by {}: {}", playerId, e.getMessage());
            sendError(session, ErrorCode.INVALID_MOVE, e.getMessage());

        } catch (GameDomainException.NotYourTurnException e) {
            log.warn("Turn Violation by {}: {}", playerId, e.getMessage());
            sendError(session, ErrorCode.NOT_YOUR_TURN, e.getMessage());

        } catch (GameDomainException.InvalidPushException e) {
            log.warn("Invalid Push by {}: {}", playerId, e.getMessage());
            sendError(session, ErrorCode.INVALID_PUSH, e.getMessage());

        } catch (GameDomainException.BonusNotAvailableException e) {
            log.warn("Bonus Abuse by {}: {}", playerId, e.getMessage());
            sendError(session, ErrorCode.BONUS_NOT_AVAILABLE, e.getMessage());

        } catch (GameDomainException.GeneralGameException e) {
            log.warn("Game Error by {}: {}", playerId, e.getMessage());
            sendError(session, ErrorCode.GENERAL, e.getMessage());

        } catch (IllegalArgumentException e) {
            log.warn("Bad Argument by {}: {}", playerId, e.getMessage());
            sendError(session, ErrorCode.GENERAL, e.getMessage());

        } catch (IllegalStateException e) {
            log.warn("Bad State by {}: {}", playerId, e.getMessage());
            sendError(session, ErrorCode.GENERAL, e.getMessage());

        } catch (Exception e) {
            log.error("Unexpected error executing command for player {}", playerId, e);
            sendError(session, ErrorCode.GENERAL, "An unexpected error occurred.");
        }
    }

    private void sendError(WebSocketSession session, ErrorCode code, String msg) {
        try {
            ActionErrorEvent error = new ActionErrorEvent();
            error.setErrorCode(code);
            error.setMessage(msg);

            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(error)));
        } catch (Exception e) {
            log.error("Failed to send error message to session {}", session.getId(), e);
        }
    }
}