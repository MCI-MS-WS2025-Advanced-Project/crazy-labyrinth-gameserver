package mci.dibse.crazylabyrinth.gameserver.presentation;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.command.*;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.event.ActionErrorEvent;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.ErrorCode;
import mci.dibse.crazylabyrinth.gameserver.presentation.mapper.CommandMapper;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.CommandType;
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
import java.util.stream.Collectors;

/**
 * WebSocket handler for the Crazy Labyrinth game server.
 * <p>
 * Handles WebSocket connections, deserializes JSON messages, and delegates to the application facade.
 * This is a thin presentation layer that translates WebSocket-specific concerns
 * (sessions, JSON) into application service calls.
 * </p>
 * <p>
 * Responsibilities:
 * - WebSocket session lifecycle management
 * - JSON serialization/deserialization
 * - Player-session association
 * - Exception handling and error message formatting
 * </p>
 */
@Component
public class GameWebSocketHandler extends TextWebSocketHandler {

    /** Logger for error and event reporting. */
    private static final Logger log = LoggerFactory.getLogger(GameWebSocketHandler.class);

    /** Manages active WebSocket connections and player associations. */
    private final WebSocketConnectionManager connectionManager;
    /** Application facade - single entry point to application layer. */
    private final GameApplicationFacade applicationFacade;
    /** ObjectMapper for JSON serialization/deserialization. */
    private final ObjectMapper objectMapper;
    /** Command mapper for transforming presentation DTOs to application commands. */
    private final CommandMapper commandMapper;
    /** Jakarta Validator for validating command DTOs. */
    private final Validator validator;

    /**
     * Constructs a GameWebSocketHandler with required dependencies.
     * @param connectionManager manages WebSocket connections and player associations
     * @param applicationFacade application facade for executing commands
     * @param objectMapper for JSON serialization/deserialization
     * @param commandMapper maps presentation DTOs to application commands
     * @param validator Jakarta validator for DTO validation
     */
    public GameWebSocketHandler(WebSocketConnectionManager connectionManager,
                                GameApplicationFacade applicationFacade,
                                ObjectMapper objectMapper,
                                CommandMapper commandMapper,
                                Validator validator) {
        this.connectionManager = connectionManager;
        this.applicationFacade = applicationFacade;
        this.objectMapper = objectMapper;
        this.commandMapper = commandMapper;
        this.validator = validator;
    }

    /**
     * Invoked after a new WebSocket connection is established.
     * Adds the session to the connection manager.
     * @param session the newly established WebSocketSession
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        connectionManager.addSession(session);
    }

    /**
     * Invoked after a WebSocket connection is closed.
     * Removes the session and handles player disconnect logic.
     * @param session the closed WebSocketSession
     * @param status the close status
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

            CommandType type = CommandType.valueOf(rootNode.get("type").asText());

            if (type == CommandType.CONNECT) {
                handleConnect(session, rootNode);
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
     * @param session the WebSocketSession
     * @param node the JSON node representing the command
     */
    private void handleConnect(WebSocketSession session, JsonNode node) {
        if (connectionManager.getPlayerId(session.getId()) != null) {
            sendError(session, "Already connected. Please send DISCONNECT first.");
            return;
        }

        String assignedPlayerId = null;
        boolean sessionRegistered = false;

        try {
            ConnectCommand wsCmd = objectMapper.treeToValue(node, ConnectCommand.class);
            validateCommand(wsCmd);

            String playerIdForCommand = wsCmd.playerId();
            if (playerIdForCommand == null || playerIdForCommand.isBlank()) {
                playerIdForCommand = java.util.UUID.randomUUID().toString();
            }

            connectionManager.registerPlayerSession(playerIdForCommand, session.getId());
            sessionRegistered = true;
            assignedPlayerId = playerIdForCommand;
            log.debug("Pre-registered session {} with player ID {}", session.getId(), assignedPlayerId);

            var appCmd = new mci.dibse.crazylabyrinth.gameserver.application.command.ConnectCommand(
                wsCmd.username(),
                playerIdForCommand
            );

            String confirmedPlayerId = applicationFacade.connectPlayer(appCmd);

            if (!assignedPlayerId.equals(confirmedPlayerId)) {
                log.error("Player ID mismatch: expected={}, returned={}", assignedPlayerId, confirmedPlayerId);
                throw new IllegalStateException("Player ID mismatch from application layer");
            }

            log.debug("Successfully connected player {} with session {}", assignedPlayerId, session.getId());

        } catch (ValidationException e) {
            log.warn("Validation error for session {}: {}", session.getId(), e.getMessage());

            if (sessionRegistered && assignedPlayerId != null) {
                connectionManager.unregisterPlayerSession(assignedPlayerId);
            }

            sendError(session, "Connection failed: " + e.getMessage());
        } catch (GameException | ApplicationException e) {
            log.warn("Connection failed for session {}: {}", session.getId(), e.getMessage());

            if (sessionRegistered && assignedPlayerId != null) {
                connectionManager.unregisterPlayerSession(assignedPlayerId);
            }

            sendError(session, "Connection failed: " + e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error handling CONNECT for session {}", session.getId(), e);

            if (sessionRegistered && assignedPlayerId != null) {
                connectionManager.unregisterPlayerSession(assignedPlayerId);
            }

            sendError(session, "Connection failed: Internal server error");
        }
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
     * @param playerId the player ID
     * @param node the JSON node representing the command
     * @throws JsonProcessingException if deserialization fails
     */
    private void routeCommand(String playerId, JsonNode node) throws JsonProcessingException {
        CommandType type = CommandType.valueOf(node.get("type").asText());

        switch (type) {
            case DISCONNECT -> {
                var wsCmd = objectMapper.treeToValue(node, DisconnectCommand.class);
                validateCommand(wsCmd);
                applicationFacade.disconnectPlayer(playerId);
            }
            case START_GAME -> {
                var wsCmd = objectMapper.treeToValue(node, StartGameCommand.class);
                validateCommand(wsCmd);
                applicationFacade.startGame(playerId, commandMapper.toApplication(wsCmd));
            }
            case TOGGLE_AI -> {
                var wsCmd = objectMapper.treeToValue(node, ToggleAICommand.class);
                validateCommand(wsCmd);
                applicationFacade.toggleAiControl(playerId, commandMapper.toApplication(wsCmd));
            }
            case PUSH_TILE -> {
                var wsCmd = objectMapper.treeToValue(node, PushTileCommand.class);
                validateCommand(wsCmd);
                applicationFacade.pushTile(playerId, commandMapper.toApplication(wsCmd));
            }
            case MOVE_PAWN -> {
                var wsCmd = objectMapper.treeToValue(node, MovePawnCommand.class);
                validateCommand(wsCmd);
                applicationFacade.movePawn(playerId, commandMapper.toApplication(wsCmd));
            }
            case USE_BEAM -> {
                var wsCmd = objectMapper.treeToValue(node, UseBeamCommand.class);
                validateCommand(wsCmd);
                applicationFacade.useBeamBonus(playerId, commandMapper.toApplication(wsCmd));
            }
            case USE_SWAP -> {
                var wsCmd = objectMapper.treeToValue(node, UseSwapCommand.class);
                validateCommand(wsCmd);
                applicationFacade.useSwapBonus(playerId, commandMapper.toApplication(wsCmd));
            }
            case USE_PUSH_FIXED -> {
                var wsCmd = objectMapper.treeToValue(node, UsePushFixedCommand.class);
                validateCommand(wsCmd);
                applicationFacade.usePushFixedBonus(playerId, commandMapper.toApplication(wsCmd));
            }
            case USE_PUSH_TWICE -> {
                var wsCmd = objectMapper.treeToValue(node, UsePushTwiceCommand.class);
                validateCommand(wsCmd);
                applicationFacade.usePushTwiceBonus(playerId, commandMapper.toApplication(wsCmd));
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

