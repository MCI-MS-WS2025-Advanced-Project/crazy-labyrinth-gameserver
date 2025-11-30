package mci.dibse.crazylabyrinth.gameserver.presentation;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import mci.dibse.crazylabyrinth.gameserver.application.dto.message.command.*;
import mci.dibse.crazylabyrinth.gameserver.application.dto.message.command.*;
import mci.dibse.crazylabyrinth.gameserver.application.dto.message.event.ActionErrorEvent;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameplayService;
import mci.dibse.crazylabyrinth.gameserver.application.service.LobbyService;
import mci.dibse.crazylabyrinth.gameserver.application.service.NotificationService;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameDomainException;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.websocket.SessionManager;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.CommandType;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.ErrorCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

/**
 * Handles WebSocket connections and messages for the Crazy Labyrinth game server.
 * <p>
 * Receives raw JSON messages, deserializes them, and delegates to the application layer.
 * Translates domain exceptions into API error events and manages player-session associations.
 * </p>
 */
@Component
public class GameWebSocketHandler extends TextWebSocketHandler {

    /** Logger for error and event reporting. */
    private static final Logger log = LoggerFactory.getLogger(GameWebSocketHandler.class);

    /** Manages active WebSocket sessions and player associations. */
    private final SessionManager sessionManager;
    /** Service for sending notifications to clients. */
    private final NotificationService notificationService;
    /** Service for handling gameplay commands. */
    private final GameplayService gameplayService;
    /** Service for handling lobby commands. */
    private final LobbyService lobbyService;
    /** ObjectMapper for JSON serialization/deserialization. */
    private final ObjectMapper objectMapper;

    /**
     * Constructs a GameWebSocketHandler with required dependencies.
     * @param sessionManager manages WebSocket sessions and player associations
     * @param notificationService sends notifications to clients
     * @param gameplayService handles gameplay commands
     * @param lobbyService handles lobby commands
     * @param objectMapper for JSON serialization/deserialization
     */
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

    /**
     * Invoked after a new WebSocket connection is established.
     * Adds the session to the session manager.
     * @param session the newly established WebSocketSession
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessionManager.addSession(session);
    }

    /**
     * Invoked after a WebSocket connection is closed.
     * Removes the session and handles player disconnect logic.
     * @param session the closed WebSocketSession
     * @param status the close status
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String playerId = sessionManager.getPlayerId(session.getId());
        sessionManager.removeSession(session.getId());
        if (playerId != null) {
            lobbyService.handleDisconnect(playerId);
            gameplayService.handlePlayerDisconnect(playerId);
        }
    }

    /**
     * Handles incoming text messages from clients.
     * Deserializes JSON, determines command type, and delegates to appropriate handler.
     * Sends error events for invalid or failed commands.
     * @param session the WebSocketSession sending the message
     * @param message the incoming TextMessage
     */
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

    /**
     * Handles CONNECT commands, registers player-session association, and sends connection acknowledgement.
     * @param session the WebSocketSession
     * @param node the JSON node representing the command
     * @throws Exception if deserialization or connection fails
     */
    private void handleConnect(WebSocketSession session, JsonNode node) throws Exception {
        String existingPlayerId = sessionManager.getPlayerId(session.getId());
        if (existingPlayerId != null) {
            sendError(session, ErrorCode.GENERAL, "Already connected. Please send DISCONNECT first.");
            return;
        }

        try {
            ConnectCommand cmd = objectMapper.treeToValue(node, ConnectCommand.class);
            String playerId = lobbyService.handleConnect(cmd);

            sessionManager.registerPlayerSession(playerId, session.getId());
            notificationService.sendConnectAck(playerId);
            notificationService.sendServerInfo(playerId);
        } catch (GameDomainException | IllegalStateException e) {
            sendError(session, ErrorCode.GENERAL, e.getMessage());
        }
    }

    /**
     * Handles gameplay-related commands, delegates to the appropriate gameplay service method,
     * and sends error events for domain exceptions.
     * @param session the WebSocketSession
     * @param type the command type
     * @param node the JSON node representing the command
     */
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
                case DISCONNECT -> sessionManager.closeConnection(playerId, "Disconnected by client request.");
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

    /**
     * Sends an error event to the client via WebSocket.
     * @param session the WebSocketSession
     * @param code the error code
     * @param msg the error message
     */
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