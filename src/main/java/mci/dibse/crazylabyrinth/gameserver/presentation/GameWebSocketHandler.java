package mci.dibse.crazylabyrinth.gameserver.presentation;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import mci.dibse.crazylabyrinth.gameserver.application.dto.message.command.*;
import mci.dibse.crazylabyrinth.gameserver.application.dto.message.event.ActionErrorEvent;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.websocket.SessionManager;
import mci.dibse.crazylabyrinth.gameserver.presentation.api.ApiRequest;
import mci.dibse.crazylabyrinth.gameserver.presentation.api.ApiResponse;
import mci.dibse.crazylabyrinth.gameserver.presentation.api.GameApi;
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
 * WebSocket adapter for the Crazy Labyrinth game server.
 * <p>
 * Handles WebSocket connections, deserializes JSON messages, and delegates to {@link GameApi}.
 * This is a thin presentation layer adapter that translates WebSocket-specific concerns
 * (sessions, JSON) into protocol-agnostic API requests.
 * </p>
 * <p>
 * Responsibilities:
 * - WebSocket session lifecycle management
 * - JSON serialization/deserialization
 * - Player-session association
 * - Translating API responses to WebSocket messages
 * </p>
 */
@Component
public class GameWebSocketHandler extends TextWebSocketHandler {

    /** Logger for error and event reporting. */
    private static final Logger log = LoggerFactory.getLogger(GameWebSocketHandler.class);

    /** Manages active WebSocket sessions and player associations. */
    private final SessionManager sessionManager;
    /** Protocol-agnostic game API - single entry point to application layer. */
    private final GameApi gameApi;
    /** ObjectMapper for JSON serialization/deserialization. */
    private final ObjectMapper objectMapper;

    /**
     * Constructs a GameWebSocketHandler with required dependencies.
     * <p>
     * Depends on {@link GameApi} as the single, protocol-agnostic entry point
     * to the application layer. This ensures clean separation between transport
     * concerns (WebSocket) and business logic.
     * </p>
     * @param sessionManager manages WebSocket sessions and player associations
     * @param gameApi protocol-agnostic game API
     * @param objectMapper for JSON serialization/deserialization
     */
    public GameWebSocketHandler(SessionManager sessionManager,
                                GameApi gameApi,
                                ObjectMapper objectMapper) {
        this.sessionManager = sessionManager;
        this.gameApi = gameApi;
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
            DisconnectCommand disconnectCmd = new DisconnectCommand(null);
            ApiRequest<DisconnectCommand> request = new ApiRequest<>(playerId, disconnectCmd);
            gameApi.executeCommand(request);
        }
    }

    /**
     * Handles incoming text messages from clients.
     * Deserializes JSON, determines command type, and delegates to GameApi.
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

            // Handle CONNECT specially as it establishes the player-session association
            if (type == CommandType.CONNECT) {
                handleConnect(session, rootNode);
            } else {
                handleCommand(session, rootNode);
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

            // For CONNECT, use the username as temporary identifier (actual playerId will be assigned)
            String username = cmd.username();
            ApiRequest<ConnectCommand> request = new ApiRequest<>(username, cmd);
            ApiResponse<String> response = gameApi.executeCommand(request);

            if (response.isSuccess()) {
                // Get the assigned playerId from the response
                String assignedPlayerId = response.getData();
                if (assignedPlayerId != null) {
                    sessionManager.registerPlayerSession(assignedPlayerId, session.getId());
                    log.debug("Registered player {} with session {}", assignedPlayerId, session.getId());
                } else {
                    log.error("CONNECT succeeded but no playerId returned");
                    sendError(session, ErrorCode.GENERAL, "Connection failed: no player ID assigned");
                }
                // Connect acknowledgment and server info are sent by the application layer via events
            } else {
                sendError(session, ErrorCode.GENERAL, response.getErrorMessage());
            }
        } catch (Exception e) {
            log.error("Error handling CONNECT for session {}", session.getId(), e);
            sendError(session, ErrorCode.GENERAL, "Connection failed: " + e.getMessage());
        }
    }

    /**
     * Handles gameplay-related commands, delegates to the appropriate gameplay service method,
     * and sends error events for domain exceptions.
     * @param session the WebSocketSession
     * @param node the JSON node representing the command
     */
    private void handleCommand(WebSocketSession session, JsonNode node) {
        String playerId = sessionManager.getPlayerId(session.getId());
        if (playerId == null) {
            sendError(session, ErrorCode.GENERAL, "Not authenticated. Send CONNECT first.");
            return;
        }

        try {
            // Deserialize to the appropriate command type
            Command command = deserializeCommand(node);

            // Create API request and execute
            ApiRequest<Command> request = new ApiRequest<>(playerId, command);
            ApiResponse<String> response = gameApi.executeCommand(request);

            // Handle errors (success events are sent via domain events)
            if (!response.isSuccess()) {
                sendError(session, ErrorCode.GENERAL, response.getErrorMessage());
            }
        } catch (JsonProcessingException e) {
            log.error("JSON Error for player {}", playerId, e);
            sendError(session, ErrorCode.GENERAL, "Invalid JSON format for command");
        } catch (Exception e) {
            log.warn("Command execution error for player {}: {}", playerId, e.getMessage());
            sendError(session, ErrorCode.GENERAL, e.getMessage());
        }
    }

    /**
     * Deserializes a JSON node to the appropriate command type based on the "type" field.
     * @param node the JSON node
     * @return the deserialized command
     * @throws JsonProcessingException if deserialization fails
     */
    private Command deserializeCommand(JsonNode node) throws JsonProcessingException {
        CommandType type = CommandType.valueOf(node.get("type").asText());

        return switch (type) {
            case START_GAME -> objectMapper.treeToValue(node, StartGameCommand.class);
            case PUSH_TILE -> objectMapper.treeToValue(node, PushTileCommand.class);
            case MOVE_PAWN -> objectMapper.treeToValue(node, MovePawnCommand.class);
            case TOGGLE_AI -> objectMapper.treeToValue(node, ToggleAICommand.class);
            case USE_BEAM -> objectMapper.treeToValue(node, UseBeamCommand.class);
            case USE_SWAP -> objectMapper.treeToValue(node, UseSwapCommand.class);
            case USE_PUSH_FIXED -> objectMapper.treeToValue(node, UsePushFixedCommand.class);
            case USE_PUSH_TWICE -> objectMapper.treeToValue(node, UsePushTwiceCommand.class);
            case DISCONNECT -> objectMapper.treeToValue(node, DisconnectCommand.class);
            default -> throw new IllegalArgumentException("Unknown command type: " + type);
        };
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

