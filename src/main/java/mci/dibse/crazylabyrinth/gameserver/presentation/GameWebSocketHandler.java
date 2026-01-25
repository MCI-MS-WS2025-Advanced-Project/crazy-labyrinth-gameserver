package mci.dibse.crazylabyrinth.gameserver.presentation;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import mci.dibse.crazylabyrinth.gameserver.application.command.DisconnectCommand;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerContextService;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.command.*;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.CommandTypeDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.event.ActionErrorEventDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.event.ServerInfoEventDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.ErrorCodeDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.mapper.CommandMapper;
import mci.dibse.crazylabyrinth.gameserver.presentation.mapper.ExceptionToErrorCodeMapper;
import mci.dibse.crazylabyrinth.gameserver.application.exception.ApplicationException;
import mci.dibse.crazylabyrinth.gameserver.application.facade.GameApplicationFacade;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import mci.dibse.crazylabyrinth.gameserver.presentation.exception.ValidationException;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.connection.ConnectionTimeoutService;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.connection.WebSocketConnectionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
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
     * Service for managing connection timeouts (authentication and reconnection).
     */
    private final ConnectionTimeoutService connectionTimeoutService;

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
     * Service for managing player identifier tokens for reconnections.
     */
    private final PlayerContextService playerContextService;

    /**
     * Repository for accessing game state to determine if reconnection is applicable.
     */
    private final GameRepositoryPort gameRepository;

    /**
     * Mapper for converting presentation DTOs to application commands.
     */
    private final CommandMapper commandMapper;

    /**
     * Mapper for converting exceptions to error codes.
     */
    private final ExceptionToErrorCodeMapper errorCodeMapper;

    /**
     * The game server version, provided via configuration.
     */
    private final String serverVersion;

    /**
     * The client-server protocol version, provided via configuration.
     */
    private final String protocolVersion;

    /**
     * The message of the day, provided via configuration.
     */
    private final String motd;

    /**
     * Constructs a GameWebSocketHandler with required dependencies.
     * @param connectionManager manages WebSocket connections and player associations
     * @param connectionTimeoutService service for managing connection timeouts
     * @param applicationFacade application facade for executing game commands
     * @param objectMapper for JSON serialization/deserialization
     * @param validator Jakarta validator for DTO validation
     * @param playerContextService service for managing player identifier tokens
     * @param gameRepository repository for accessing game state
     * @param commandMapper mapper for converting DTOs to application commands
     * @param errorCodeMapper mapper for converting exceptions to error codes
     * @param serverVersion the game server version from configuration
     * @param protocolVersion the client-server protocol version from configuration
     * @param motd the message of the day from configuration
     */
    public GameWebSocketHandler(WebSocketConnectionManager connectionManager,
                                ConnectionTimeoutService connectionTimeoutService,
                                GameApplicationFacade applicationFacade,
                                ObjectMapper objectMapper,
                                Validator validator,
                                PlayerContextService playerContextService,
                                GameRepositoryPort gameRepository,
                                CommandMapper commandMapper,
                                ExceptionToErrorCodeMapper errorCodeMapper,
                                @Value("${game.server.version}") String serverVersion,
                                @Value("${game.server.protocol-version}") String protocolVersion,
                                @Value("${game.server.motd}") String motd) {
        this.connectionManager = connectionManager;
        this.connectionTimeoutService = connectionTimeoutService;
        this.applicationFacade = applicationFacade;
        this.objectMapper = objectMapper;
        this.validator = validator;
        this.playerContextService = playerContextService;
        this.gameRepository = gameRepository;
        this.commandMapper = commandMapper;
        this.errorCodeMapper = errorCodeMapper;
        this.serverVersion = serverVersion;
        this.protocolVersion = protocolVersion;
        this.motd = motd;
    }

    /**
     * Invoked immediately after a new WebSocket connection is established.
     * <p>
     * Registers the session with the connection manager, starts the authentication timeout,
     * and sends a server info message to the client.
     * </p>
     * @param session the newly established WebSocketSession
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        log.info("WebSocket connection established: sessionId={}", session.getId());
        connectionManager.addSession(session);
        connectionTimeoutService.startAuthTimeout(session.getId());
        sendServerInfoToSession(session);
    }

    /**
     * Invoked after a WebSocket connection is closed or after a connection error occurs.
     * <p>
     * Handles unintentional disconnects (websocket connection lost, network issues, etc.).
     * Removes the session from the connection manager, cleans up any pending timeouts,
     * retrieves the associated player ID, and notifies the application layer of the disconnection.
     * </p>
     * <p>
     * For intentional disconnects (DISCONNECT command), the player is already handled by
     * {@link #handleDisconnect(WebSocketSession)} and unregistered, so playerId will be null here.
     * </p>
     * @param session the closed WebSocketSession
     * @param status the close status code and reason
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        log.info("WebSocket connection closed: sessionId={}, closeStatus={}", session.getId(), status);
        connectionTimeoutService.cleanupSession(session.getId());
        String playerId = connectionManager.getPlayerId(session.getId());
        connectionManager.removeSession(session.getId());
        if (playerId != null) {
            log.debug("Processing unintentional disconnect for player {}", playerId);
            try {
                DisconnectCommand cmd = new DisconnectCommand(playerId, false);
                applicationFacade.disconnectPlayer(cmd);
            } catch (Exception e) {
                log.error("Error handling unintentional disconnect for player {}", playerId, e);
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

            CommandTypeDTO type =
                CommandTypeDTO.valueOf(
                    rootNode.get("type").asText()
                );

            if (type == CommandTypeDTO.CONNECT) {
                handleConnect(session, rootNode);
            } else if (type == CommandTypeDTO.DISCONNECT) {
                handleDisconnect(session);
            } else {
                handleCommand(session, rootNode);
            }
        } catch (IllegalArgumentException e) {
            log.warn("Invalid message from session {}: {}", session.getId(), e.getMessage());
            sendError(session, ErrorCodeDTO.INVALID_COMMAND, "Invalid command structure: " + e.getMessage());
        } catch (Exception e) {
            log.error("Error handling message from session {}", session.getId(), e);
            sendError(session, ErrorCodeDTO.GENERAL, "Internal Server Error");
        }
    }

    /**
     * Handles CONNECT commands and registers player-session association.
     * Supports both new connections and reconnections using identifier tokens.
     * Identifier tokens are only validated and used for reconnection when the game is IN_PROGRESS.
     * When the game is in LOBBY state, identifier tokens are ignored, allowing players to rejoin.
     * @param session the WebSocketSession
     * @param node the JSON node representing the command
     */
    private void handleConnect(WebSocketSession session, JsonNode node) {
        if (connectionManager.getPlayerId(session.getId()) != null) {
            sendError(session, ErrorCodeDTO.INVALID_COMMAND, "Already connected. Please send DISCONNECT first.");
            return;
        }

        String playerIdToAssign = null;
        boolean sessionRegistered = false;

        try {
            ConnectCommandDTO dto = objectMapper.treeToValue(node, ConnectCommandDTO.class);
            validateCommand(dto);

            // Check game status to determine if identifier token should be used
            Game currentGame = gameRepository.getGame();
            boolean shouldUseIdentifierToken = dto.identifierToken() != null
                    && currentGame != null
                    && currentGame.getStatus() == GameStatus.IN_PROGRESS;

            // Only use identifier token for reconnection if game is in progress
            if (shouldUseIdentifierToken) {
                playerIdToAssign = playerContextService.getPlayerIdByToken(dto.identifierToken());

                if (playerIdToAssign == null) {
                    log.warn("Reconnection attempt with invalid token for session {} while game is IN_PROGRESS", session.getId());
                    sendError(session, ErrorCodeDTO.PLAYER_NOT_FOUND,
                            "Reconnection refused. Invalid IdentifierToken. " +
                                    "Please wait for the game to finish and reconnect when server is in LOBBY state.");
                    return;
                }
            } else {
                // Ignore identifier token if provided when game is in LOBBY or no game exists
                if (dto.identifierToken() != null) {
                    log.info("Ignoring identifier token for session {} because game is in LOBBY state", session.getId());
                }
                playerIdToAssign = UUID.randomUUID().toString();
            }

            connectionManager.registerPlayerSession(playerIdToAssign, session.getId());
            sessionRegistered = true;

            log.debug("Pre-registered session {} with player ID {}", session.getId(), playerIdToAssign);

            String assignedPlayerId;
            if (shouldUseIdentifierToken) {
                assignedPlayerId = applicationFacade.reconnectPlayer(dto.identifierToken());
                connectionTimeoutService.cancelReconnectTimeout(assignedPlayerId);
            } else {
                var command = commandMapper.toCommand(dto);
                assignedPlayerId = applicationFacade.connectPlayer(playerIdToAssign, command);
            }

            connectionTimeoutService.cancelAuthTimeout(session.getId());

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

            ErrorCodeDTO errorCode = errorCodeMapper.mapExceptionToErrorCode(e);
            sendError(session, errorCode, "Connection failed: " + e.getMessage());
        } catch (GameException | ApplicationException e) {
            log.warn("Connection failed for session {}: {}", session.getId(), e.getMessage());

            if (sessionRegistered && playerIdToAssign != null) {
                connectionManager.unregisterPlayerSession(playerIdToAssign);
            }

            ErrorCodeDTO errorCode = errorCodeMapper.mapExceptionToErrorCode(e);
            sendError(session, errorCode, "Connection failed: " + e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error handling CONNECT for session {}", session.getId(), e);

            if (sessionRegistered && playerIdToAssign != null) {
                connectionManager.unregisterPlayerSession(playerIdToAssign);
            }

            sendError(session, ErrorCodeDTO.GENERAL, "Connection failed: Internal server error");
        }
    }

    /**
     * Handles DISCONNECT commands (intentional client disconnect).
     * Invalidates the player's token immediately and closes the connection.
     * @param session the WebSocketSession
     */
    public void handleDisconnect(WebSocketSession session) {
        String playerId = connectionManager.getPlayerId(session.getId());
        log.info("Processing intentional disconnect: sessionId={}, playerId={}", session.getId(), playerId);
        if (playerId != null) {
            connectionManager.unregisterPlayerSession(playerId);

            try {
                DisconnectCommand cmd = new DisconnectCommand(playerId, true);
                applicationFacade.disconnectPlayer(cmd);
                log.debug("Player {} disconnected successfully", playerId);
            } catch (Exception e) {
                log.error("Error handling intentional disconnect for player {}", playerId, e);
            }
        }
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
            sendError(session, ErrorCodeDTO.PLAYER_NOT_CONNECTED, "Not authenticated. Send CONNECT first.");
            return;
        }

        try {
            routeCommand(playerId, node);
        } catch (JsonProcessingException e) {
            log.error("JSON error for player {}", playerId, e);
            sendError(session, ErrorCodeDTO.INVALID_COMMAND, "Invalid JSON format for command");
        } catch (ValidationException e) {
            log.warn("Validation error for player {}: {}", playerId, e.getMessage());
            ErrorCodeDTO errorCode = errorCodeMapper.mapExceptionToErrorCode(e);
            sendError(session, errorCode, e.getMessage());
        } catch (GameException | ApplicationException e) {
            log.warn("Command execution error for player {}: {}", playerId, e.getMessage());
            ErrorCodeDTO errorCode = errorCodeMapper.mapExceptionToErrorCode(e);
            sendError(session, errorCode, e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error executing command for player {}", playerId, e);
            sendError(session, ErrorCodeDTO.GENERAL, "Internal server error");
        }
    }

    /**
     * Deserializes and routes a command to the appropriate application facade method.
     * Deserializes to presentation DTOs, validates, maps to application commands, and delegates to facade.
     * @param playerId the player ID
     * @param node the JSON node representing the command
     * @throws JsonProcessingException if deserialization fails
     */
    private void routeCommand(String playerId, JsonNode node) throws JsonProcessingException {
        CommandTypeDTO type = CommandTypeDTO.valueOf(node.get("type").asText());
        log.debug("Routing command: type={}, playerId={}", type, playerId);

        switch (type) {
            case START_GAME -> {
                var dto = objectMapper.treeToValue(node, StartGameCommandDTO.class);
                validateCommand(dto);
                var cmd = commandMapper.toCommand(playerId, dto);
                applicationFacade.startGame(cmd);
            }
            case TOGGLE_AI -> {
                var dto = objectMapper.treeToValue(node, ToggleAICommandDTO.class);
                validateCommand(dto);
                var cmd = commandMapper.toCommand(playerId, dto);
                applicationFacade.toggleAiControl(cmd);
            }
            case PUSH_TILE -> {
                var dto = objectMapper.treeToValue(node, PushTileCommandDTO.class);
                validateCommand(dto);
                var cmd = commandMapper.toCommand(playerId, dto);
                applicationFacade.pushTile(cmd);
            }
            case MOVE_PAWN -> {
                var dto = objectMapper.treeToValue(node, MovePawnCommandDTO.class);
                validateCommand(dto);
                var cmd = commandMapper.toCommand(playerId, dto);
                applicationFacade.movePawn(cmd);
            }
            case USE_BEAM -> {
                var dto = objectMapper.treeToValue(node, UseBeamCommandDTO.class);
                validateCommand(dto);
                var cmd = commandMapper.toCommand(playerId, dto);
                applicationFacade.useBeamBonus(cmd);
            }
            case USE_SWAP -> {
                var dto = objectMapper.treeToValue(node, UseSwapCommandDTO.class);
                validateCommand(dto);
                var cmd = commandMapper.toCommand(playerId, dto);
                applicationFacade.useSwapBonus(cmd);
            }
            case USE_PUSH_FIXED -> {
                var dto = objectMapper.treeToValue(node, UsePushFixedCommandDTO.class);
                validateCommand(dto);
                var cmd = commandMapper.toCommand(playerId, dto);
                applicationFacade.usePushFixedBonus(cmd);
            }
            case USE_PUSH_TWICE -> {
                var dto = objectMapper.treeToValue(node, UsePushTwiceCommandDTO.class);
                validateCommand(dto);
                var cmd = commandMapper.toCommand(playerId, dto);
                applicationFacade.usePushTwiceBonus(cmd);
            }
            case ROTATE_TILE -> {
                var dto = objectMapper.treeToValue(node, RotateTileCommandDTO.class);
                validateCommand(dto);
                var cmd = commandMapper.toCommand(playerId, dto);
                applicationFacade.rotateTile(cmd);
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
     * @param errorCode the error code for the error
     * @param message the error message
     */
    private void sendError(WebSocketSession session, ErrorCodeDTO errorCode, String message) {
        try {
            ActionErrorEventDTO error = new ActionErrorEventDTO();
            error.setErrorCode(errorCode);
            error.setMessage(message);

            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(error)));
        } catch (Exception e) {
            log.error("Failed to send error message to session {}", session.getId(), e);
        }
    }

    /**
     * Sends server information to a specific session (before authentication).
     * This is sent immediately upon connection establishment to inform the client about server details.
     * @param session the WebSocketSession
     */
    private void sendServerInfoToSession(WebSocketSession session) {
        try {
            ServerInfoEventDTO payload = new ServerInfoEventDTO(
                java.time.Instant.now().toString(),
                serverVersion,
                protocolVersion,
                motd
            );
            String json = objectMapper.writeValueAsString(payload);
            connectionManager.sendToSessionById(session.getId(), json);
            log.debug("Sent server info to session {}", session.getId());
        } catch (Exception e) {
            log.error("Failed to send server info to session {}", session.getId(), e);
        }
    }
}

