package mci.dibse.crazylabyrinth.gameserver.presentation;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import mci.dibse.crazylabyrinth.gameserver.application.command.*;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerIdentifierTokenService;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.event.ActionErrorEvent;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.event.ConnectAckEvent;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.ErrorCode;
import mci.dibse.crazylabyrinth.gameserver.application.exception.ApplicationException;
import mci.dibse.crazylabyrinth.gameserver.application.facade.GameApplicationFacade;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.presentation.exception.ValidationException;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.connection.WebSocketConnectionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * WebSocket handler for the Crazy Labyrinth game server.
 * <p>
 * Implements Spring's TextWebSocketHandler to manage WebSocket connections and process
 * incoming game commands. Serves as the presentation layer interface for WebSocket clients,
 * handling JSON deserialization and validation before delegating to the application facade.
 * </p>
 * <p>
 * Responsibilities:
 * - WebSocket session lifecycle management (connection established, closed)
 * - JSON message parsing and command deserialization
 * - Input validation and error handling
 * - Player-session association via connection manager
 * - Exception handling with appropriate error responses
 * </p>
 */
@Component
public class GameWebSocketHandler extends TextWebSocketHandler {

    /**
     * Logger for diagnostic and error reporting.
     */
    private static final Logger log = LoggerFactory.getLogger(GameWebSocketHandler.class);

    /**
     * Manages active WebSocket connections and player-session associations.
     */
    private final WebSocketConnectionManager connectionManager;

    /**
     * Application facade - single entry point to the application layer for all game commands.
     */
    private final GameApplicationFacade applicationFacade;

    /**
     * Serializes and deserializes JSON messages for WebSocket communication.
     */
    private final ObjectMapper objectMapper;

    /**
     * Jakarta validator for validating game command DTOs against constraints.
     */
    private final Validator validator;

    /**
     * Service for managing player identifier tokens.
     */
    private final PlayerIdentifierTokenService tokenService;

    /**
     * Constructs a GameWebSocketHandler with required dependencies.
     * @param connectionManager manages WebSocket connections and player associations
     * @param applicationFacade application facade for executing game commands
     * @param objectMapper for JSON serialization/deserialization
     * @param validator Jakarta validator for DTO validation
     * @param tokenService service for managing player identifier tokens
     */
    public GameWebSocketHandler(WebSocketConnectionManager connectionManager,
                                GameApplicationFacade applicationFacade,
                                ObjectMapper objectMapper,
                                Validator validator,
                                PlayerIdentifierTokenService tokenService) {
        this.connectionManager = connectionManager;
        this.applicationFacade = applicationFacade;
        this.objectMapper = objectMapper;
        this.validator = validator;
        this.tokenService = tokenService;
    }

    /**
     * Invoked immediately after a new WebSocket connection is established.
     * <p>
     * Registers the session with the connection manager and sends a server info message to the client.
     * </p>
     * @param session the newly established WebSocketSession
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        connectionManager.addSession(session);
    }

    /**
     * Invoked after a WebSocket connection is closed or after a connection error occurs.
     * <p>
     * Removes the session from the connection manager, retrieves the associated player ID,
     * and notifies the application layer of the disconnection.
     * </p>
     * @param session the closed WebSocketSession
     * @param status the close status code and reason
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String playerId = connectionManager.getPlayerId(session.getId());
        connectionManager.removeSession(session.getId());
        if (playerId != null) {
            try {
                applicationFacade.disconnectPlayer(playerId);
            } catch (Exception e) {
                log.error("Error handling disconnect for player {}", playerId, e);
            }
        }
    }

    /**
     * Handles incoming text messages from clients.
     * Deserializes JSON, determines command type, and delegates to the application facade.
     * @param session the WebSocketSession sending the message
     * @param message the incoming TextMessage
     */
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        try {
            JsonNode rootNode = objectMapper.readTree(message.getPayload());

            if (!rootNode.has("type")) {
                throw new IllegalArgumentException("Missing 'type' field");
            }

            CommandType type =
                CommandType.valueOf(
                    rootNode.get("type").asText()
                );

            if (type == CommandType.CONNECT) {
                handleConnect(session, rootNode);
            } else if (type == CommandType.DISCONNECT) {
                handleDisconnect(session);
            } else {
                handleCommand(session, rootNode);
            }
        } catch (IllegalArgumentException e) {
            log.warn("Invalid message from session {}: {}", session.getId(), e.getMessage());
            sendError(session, "Invalid command structure: " + e.getMessage());
        } catch (Exception e) {
            log.error("Error handling message from session {}", session.getId(), e);
            sendError(session, "Internal Server Error");
        }
    }

    /**
     * Handles CONNECT commands and registers player-session association.
     * Supports both new connections and reconnections using identifier tokens.
     * @param session the WebSocketSession
     * @param node the JSON node representing the command
     */
    private void handleConnect(WebSocketSession session, JsonNode node) {
        if (connectionManager.getPlayerId(session.getId()) != null) {
            sendError(session, "Already connected. Please send DISCONNECT first.");
            return;
        }

        String playerIdToAssign = null;
        boolean sessionRegistered = false;

        try {
            ConnectCommand cmd = objectMapper.treeToValue(node, ConnectCommand.class);
            validateCommand(cmd);

            playerIdToAssign = cmd.identifierToken() != null
                    ? tokenService.getPlayerIdByToken(cmd.identifierToken())
                    : UUID.randomUUID().toString();

            connectionManager.registerPlayerSession(playerIdToAssign, session.getId());
            sessionRegistered = true;

            log.debug("Pre-registered session {} with player ID {}", session.getId(), playerIdToAssign);

            String assignedPlayerId;
            if (cmd.identifierToken() != null) {
                assignedPlayerId = applicationFacade.reconnectPlayer(cmd.identifierToken());
            } else {
                assignedPlayerId = applicationFacade.connectPlayer(playerIdToAssign, cmd);
            }

            log.debug("Successfully connected player {} with session {}", assignedPlayerId, session.getId());

            if (!assignedPlayerId.equals(playerIdToAssign)) {
                connectionManager.unregisterPlayerSession(playerIdToAssign);
                connectionManager.registerPlayerSession(assignedPlayerId, session.getId());
                log.debug("Updated session {} to new player ID {}", session.getId(), assignedPlayerId);
            }

        } catch (ValidationException e) {
            log.warn("Validation error for session {}: {}", session.getId(), e.getMessage());

            if (sessionRegistered && playerIdToAssign != null) {
                connectionManager.unregisterPlayerSession(playerIdToAssign);
            }

            sendError(session, "Connection failed: " + e.getMessage());
        } catch (GameException | ApplicationException e) {
            log.warn("Connection failed for session {}: {}", session.getId(), e.getMessage());

            if (sessionRegistered && playerIdToAssign != null) {
                connectionManager.unregisterPlayerSession(playerIdToAssign);
            }

            sendError(session, "Connection failed: " + e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error handling CONNECT for session {}", session.getId(), e);

            if (sessionRegistered && playerIdToAssign != null) {
                connectionManager.unregisterPlayerSession(playerIdToAssign);
            }

            sendError(session, "Connection failed: Internal server error");
        }
    }

    /**
     * Handles DISCONNECT commands and unregisters player-session association.
     * @param session the WebSocketSession
     */
    public void handleDisconnect(WebSocketSession session) {
        connectionManager.closeConnectionBySessionId(
                session.getId(),
                "Client requested disconnect"
        );
    }

    /**
     * Handles gameplay commands and delegates to the application facade.
     * @param session the WebSocketSession
     * @param node the JSON node representing the command
     */
    private void handleCommand(WebSocketSession session, JsonNode node) {
        String playerId = connectionManager.getPlayerId(session.getId());
        if (playerId == null) {
            sendError(session, "Not authenticated. Send CONNECT first.");
            return;
        }

        try {
            routeCommand(playerId, node);
        } catch (JsonProcessingException e) {
            log.error("JSON error for player {}", playerId, e);
            sendError(session, "Invalid JSON format for command");
        } catch (ValidationException e) {
            log.warn("Validation error for player {}: {}", playerId, e.getMessage());
            sendError(session, e.getMessage());
        } catch (GameException | ApplicationException e) {
            log.warn("Command execution error for player {}: {}", playerId, e.getMessage());
            sendError(session, e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error executing command for player {}", playerId, e);
            sendError(session, "Internal server error");
        }
    }

    /**
     * Deserializes and routes a command to the appropriate application facade method.
     * Deserializes directly to application commands - no intermediate DTOs needed.
     * @param playerId the player ID
     * @param node the JSON node representing the command
     * @throws JsonProcessingException if deserialization fails
     */
    private void routeCommand(String playerId, JsonNode node) throws JsonProcessingException {
        mci.dibse.crazylabyrinth.gameserver.application.command.CommandType type =
            mci.dibse.crazylabyrinth.gameserver.application.command.CommandType.valueOf(
                node.get("type").asText()
            );

        switch (type) {
            case START_GAME -> {
                var cmd = objectMapper.treeToValue(node, StartGameCommand.class);
                validateCommand(cmd);
                applicationFacade.startGame(playerId, cmd);
            }
            case TOGGLE_AI -> {
                var cmd = objectMapper.treeToValue(node, ToggleAICommand.class);
                validateCommand(cmd);
                applicationFacade.toggleAiControl(playerId, cmd);
            }
            case PUSH_TILE -> {
                var cmd = objectMapper.treeToValue(node, PushTileCommand.class);
                validateCommand(cmd);
                applicationFacade.pushTile(playerId, cmd);
            }
            case MOVE_PAWN -> {
                var cmd = objectMapper.treeToValue(node, MovePawnCommand.class);
                validateCommand(cmd);
                applicationFacade.movePawn(playerId, cmd);
            }
            case USE_BEAM -> {
                var cmd = objectMapper.treeToValue(node, UseBeamCommand.class);
                validateCommand(cmd);
                applicationFacade.useBeamBonus(playerId, cmd);
            }
            case USE_SWAP -> {
                var cmd = objectMapper.treeToValue(node, UseSwapCommand.class);
                validateCommand(cmd);
                applicationFacade.useSwapBonus(playerId, cmd);
            }
            case USE_PUSH_FIXED -> {
                var cmd = objectMapper.treeToValue(node, UsePushFixedCommand.class);
                validateCommand(cmd);
                applicationFacade.usePushFixedBonus(playerId, cmd);
            }
            case USE_PUSH_TWICE -> {
                var cmd = objectMapper.treeToValue(node, UsePushTwiceCommand.class);
                validateCommand(cmd);
                applicationFacade.usePushTwiceBonus(playerId);
            }
            default -> throw new IllegalArgumentException("Unknown command type: " + type);
        }
    }

    /**
     * Validates a command DTO using Jakarta validation.
     * @param command the command to validate
     * @param <T> the command type
     * @throws ValidationException if validation fails with constraint violation messages
     */
    private <T> void validateCommand(T command) {
        Set<ConstraintViolation<T>> violations = validator.validate(command);
        if (!violations.isEmpty()) {
            String errorMessage = violations.stream()
                    .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                    .collect(Collectors.joining(", "));
            throw new ValidationException("Validation failed: " + errorMessage);
        }
    }

    /**
     * Sends an error event to the client via WebSocket.
     * @param session the WebSocketSession
     * @param message the error message
     */
    private void sendError(WebSocketSession session, String message) {
        try {
            ActionErrorEvent error = new ActionErrorEvent();
            error.setErrorCode(ErrorCode.GENERAL);
            error.setMessage(message);

            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(error)));
        } catch (Exception e) {
            log.error("Failed to send error message to session {}", session.getId(), e);
        }
    }
}

