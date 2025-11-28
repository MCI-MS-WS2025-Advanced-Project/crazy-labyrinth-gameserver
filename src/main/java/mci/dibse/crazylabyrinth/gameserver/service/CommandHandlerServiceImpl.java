package mci.dibse.crazylabyrinth.gameserver.service;

import mci.dibse.crazylabyrinth.gameserver.message.command.*;
import mci.dibse.crazylabyrinth.gameserver.message.event.ActionErrorEvent;
import mci.dibse.crazylabyrinth.gameserver.model.enums.ErrorCode;
import mci.dibse.crazylabyrinth.gameserver.websocket.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Implementation of CommandHandlerService responsible for handling game commands from clients.
 */
@Service
public class CommandHandlerServiceImpl implements CommandHandlerService {

    private static final Logger log = LoggerFactory.getLogger(CommandHandlerServiceImpl.class);

    private final LobbyService lobbyService;
    private final GameService gameService;
    private final EventMessageService messageService;
    private final SessionManager sessionManager;

    public CommandHandlerServiceImpl(
            LobbyService lobbyService,
            GameService gameService,
            EventMessageService messageService,
            SessionManager sessionManager) {
        this.lobbyService = lobbyService;
        this.gameService = gameService;
        this.messageService = messageService;
        this.sessionManager = sessionManager;
    }

    @Override
    public void handleCommand(String sessionId, Command command) {
        log.debug("Handling command: {} from session: {}", command.getType(), sessionId);

        try {
            switch (command.getType()) {
                case CONNECT -> handleConnect(sessionId, (ConnectCommand) command);
                case DISCONNECT -> handleDisconnect(sessionId, (DisconnectCommand) command);
                case START_GAME -> handleStartGame(sessionId, (StartGameCommand) command);
                case PUSH_TILE -> handlePushTile(sessionId, (PushTileCommand) command);
                case MOVE_PAWN -> handleMovePawn(sessionId, (MovePawnCommand) command);
                case TOGGLE_AI -> handleToggleAI(sessionId, (ToggleAICommand) command);
                case USE_BEAM -> handleUseBeam(sessionId, (UseBeamCommand) command);
                case USE_SWAP -> handleUseSwap(sessionId, (UseSwapCommand) command);
                case USE_PUSH_FIXED -> handleUsePushFixed(sessionId, (UsePushFixedCommand) command);
                case USE_PUSH_TWICE -> handleUsePushTwice(sessionId, (UsePushTwiceCommand) command);
                default -> {
                    log.warn("Unknown command type: {}", command.getType());
                    sendError(sessionId, ErrorCode.GENERAL, "Unknown command type");
                }
            }
        } catch (Exception e) {
            log.error("Error handling command: {}", command.getType(), e);
            sendError(sessionId, ErrorCode.GENERAL, "Error processing command: " + e.getMessage());
        }
    }

    private void handleConnect(String sessionId, ConnectCommand command) {
        // Validate input
        if (command.getUsername() == null || command.getUsername().trim().isEmpty()) {
            sendError(sessionId, ErrorCode.GENERAL, "Username cannot be null or empty");
            return;
        }

        String playerId =
                lobbyService.addPlayer(sessionId, command.getUsername(), command.getPlayerId());
        if (playerId == null) {
            sendError(sessionId, ErrorCode.GENERAL, "Lobby is full or connection failed");
        }
    }

    private void handleDisconnect(String sessionId, DisconnectCommand command) {
        String playerId = getPlayerIdFromSession(sessionId);
        if (playerId != null) {
            lobbyService.removePlayer(playerId);
        }
    }

    private void handleStartGame(String sessionId, StartGameCommand command) {
        String playerId = getPlayerIdFromSession(sessionId);
        if (playerId == null) {
            sendError(sessionId, ErrorCode.GENERAL, "Player not found");
            return;
        }

        if (!lobbyService.isAdmin(playerId)) {
            sendError(sessionId, ErrorCode.GENERAL, "Only admin can start the game");
            return;
        }

        gameService.startGame(
                command.getBoardSize(),
                command.getTreasureCardCount(),
                command.getTotalBonusCount(),
                command.getGameDurationInSeconds());
    }

    private void handlePushTile(String sessionId, PushTileCommand command) {
        String playerId = getPlayerIdFromSession(sessionId);
        if (playerId == null) {
            sendError(sessionId, ErrorCode.GENERAL, "Player not found");
            return;
        }

        gameService.pushTile(
                playerId,
                command.getRowOrColIndex(),
                command.getDirection(),
                command.getTileEntrances());
    }

    private void handleMovePawn(String sessionId, MovePawnCommand command) {
        String playerId = getPlayerIdFromSession(sessionId);
        if (playerId == null) {
            sendError(sessionId, ErrorCode.GENERAL, "Player not found");
            return;
        }

        gameService.movePawn(playerId, command.getTargetCoordinates());
    }

    private void handleToggleAI(String sessionId, ToggleAICommand command) {
        String playerId = getPlayerIdFromSession(sessionId);
        if (playerId == null) {
            sendError(sessionId, ErrorCode.GENERAL, "Player not found");
            return;
        }

        log.info("Player {} toggled AI to: {}", playerId, command.isEnabled());
        // TODO: Implement AI toggle logic
    }

    private void handleUseBeam(String sessionId, UseBeamCommand command) {
        String playerId = getPlayerIdFromSession(sessionId);
        if (playerId == null) {
            sendError(sessionId, ErrorCode.GENERAL, "Player not found");
            return;
        }

        gameService.useBeam(playerId, command.getTargetCoordinates());
    }

    private void handleUseSwap(String sessionId, UseSwapCommand command) {
        String playerId = getPlayerIdFromSession(sessionId);
        if (playerId == null) {
            sendError(sessionId, ErrorCode.GENERAL, "Player not found");
            return;
        }

        gameService.useSwap(playerId, command.getTargetPlayerId());
    }

    private void handleUsePushFixed(String sessionId, UsePushFixedCommand command) {
        String playerId = getPlayerIdFromSession(sessionId);
        if (playerId == null) {
            sendError(sessionId, ErrorCode.GENERAL, "Player not found");
            return;
        }

        gameService.usePushFixed(
                playerId,
                command.getRowOrColIndex(),
                command.getDirection(),
                command.getTileEntrances());
    }

    private void handleUsePushTwice(String sessionId, UsePushTwiceCommand command) {
        String playerId = getPlayerIdFromSession(sessionId);
        if (playerId == null) {
            sendError(sessionId, ErrorCode.GENERAL, "Player not found");
            return;
        }

        gameService.usePushTwice(playerId);
    }

    private String getPlayerIdFromSession(String sessionId) {
        return sessionManager.getPlayerIdBySessionId(sessionId);
    }

    private void sendError(String sessionId, ErrorCode errorCode, String message) {
        messageService.sendEventToSession(sessionId, new ActionErrorEvent(errorCode, message));
    }
}
