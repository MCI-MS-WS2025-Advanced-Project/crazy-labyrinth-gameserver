package mci.dibse.crazylabyrinth.gameserver.service;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import mci.dibse.crazylabyrinth.gameserver.message.event.ActionErrorEvent;
import mci.dibse.crazylabyrinth.gameserver.message.event.GameStartedEvent;
import mci.dibse.crazylabyrinth.gameserver.model.BoardSize;
import mci.dibse.crazylabyrinth.gameserver.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.model.GameBoard;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerState;
import mci.dibse.crazylabyrinth.gameserver.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.model.enums.ErrorCode;
import org.springframework.stereotype.Service;

/**
 * Implementation of GameService managing the game state and game logic.
 */
@Service
public class GameServiceImpl implements GameService {

    private static final Logger log = LoggerFactory.getLogger(GameServiceImpl.class);

    private final EventMessageService messageService;
    private final PathfindingService pathfindingService;

    public GameServiceImpl(EventMessageService messageService, PathfindingService pathfindingService) {
        this.messageService = messageService;
        this.pathfindingService = pathfindingService;
    }

    private GameBoard gameBoard;
    private List<PlayerState> playerStates;
    private String currentPlayerId;
    private boolean gameInProgress = false;

    @Override
    public void startGame(BoardSize boardSize, int treasureCardCount, int totalBonusCount,
            Integer gameDurationInSeconds) {
        log.info("Starting game with board size {}x{}, {} treasures, {} bonuses",
                boardSize.getRows(), boardSize.getCols(), treasureCardCount, totalBonusCount);

        if (gameInProgress) {
            log.warn("Game already in progress");
            return;
        }


        // TODO: Initialize game board
        // TODO: Initialize player states from lobby players
        // TODO: Distribute treasure cards
        // TODO: Place bonuses

        gameInProgress = true;

        // Broadcast game started event
        GameStartedEvent event = new GameStartedEvent(gameBoard, playerStates);
        messageService.broadcastEvent(event);

        log.info("Game started successfully");
    }

    @Override
    public void pushTile(String playerId, int rowOrColIndex, Direction direction,
            List<Direction> tileEntrances) {
        log.debug("Player {} pushing tile at {} in direction {}", playerId, rowOrColIndex,
                direction);

        if (!gameInProgress) {
            sendError(playerId, ErrorCode.GENERAL, "Game not in progress");
            return;
        }

        // TODO: Validate it's the player's turn
        // TODO: Validate the push is legal
        // TODO: Perform the push
        // TODO: Update game state
        // TODO: Broadcast game state update
    }

    @Override
    public void movePawn(String playerId, Coordinates targetCoordinates) {
        log.debug("Player {} moving pawn to {}", playerId, targetCoordinates);

        if (!gameInProgress) {
            sendError(playerId, ErrorCode.GENERAL, "Game not in progress");
            return;
        }

        // TODO: Validate it's the player's turn

        PlayerState playerState = findPlayerState(playerId);
        if (playerState == null) {
            sendError(playerId, ErrorCode.GENERAL, "Player not found");
            log.warn("Player {} not found in game", playerId);
            return;
        }

        Coordinates currentPosition = playerState.getCurrentPosition();
        if (currentPosition == null) {
            sendError(playerId, ErrorCode.GENERAL, "Player position is null");
            log.error("Player {} has null position", playerId);
            return;
        }

        if (!pathfindingService.isPathValid(gameBoard, currentPosition, targetCoordinates)) {
            sendError(playerId, ErrorCode.INVALID_MOVE, "No valid path to target position");
            log.debug("Invalid move for player {}: no path from {} to {}", playerId,
                    currentPosition, targetCoordinates);
            return;
        }

        log.debug("Valid path found from {} to {} for player {}", currentPosition,
                targetCoordinates, playerId);

        // TODO: Perform the move
        // TODO: Check if treasure collected
        // TODO: Update game state
        // TODO: Broadcast game state update
    }

    @Override
    public void useBeam(String playerId, Coordinates targetCoordinates) {
        log.debug("Player {} using beam to {}", playerId, targetCoordinates);

        // TODO: Validate player has beam bonus
        // TODO: Perform teleportation
        // TODO: Update game state
        // TODO: Broadcast game state update
    }

    @Override
    public void useSwap(String playerId, String targetPlayerId) {
        log.debug("Player {} swapping with player {}", playerId, targetPlayerId);

        // TODO: Validate player has swap bonus
        // TODO: Perform swap
        // TODO: Update game state
        // TODO: Broadcast game state update
    }

    @Override
    public void usePushFixed(String playerId, int rowOrColIndex, Direction direction,
            List<Direction> tileEntrances) {
        log.debug("Player {} using push fixed bonus", playerId);

        // TODO: Validate player has push fixed bonus
        // TODO: Perform fixed tile push
        // TODO: Update game state
        // TODO: Broadcast game state update
    }

    @Override
    public void usePushTwice(String playerId) {
        log.debug("Player {} using push twice bonus", playerId);

        // TODO: Validate player has push twice bonus
        // TODO: Enable second push for this turn
        // TODO: Update game state
        // TODO: Broadcast game state update
    }

    @Override
    public void endGame() {
        log.info("Ending game");
        gameInProgress = false;
        gameBoard = null;
        playerStates = null;
        currentPlayerId = null;

        // TODO: Calculate rankings
        // TODO: Broadcast game over event
    }

    @Override
    public boolean isGameInProgress() {
        return gameInProgress;
    }

    @Override
    public GameBoard getGameBoard() {
        return gameBoard;
    }

    @Override
    public List<PlayerState> getPlayerStates() {
        return playerStates;
    }

    @Override
    public String getCurrentPlayerId() {
        return currentPlayerId;
    }

    private void sendError(String playerId, ErrorCode errorCode, String message) {
        messageService.sendEventToPlayer(playerId, new ActionErrorEvent(errorCode, message));
    }

    private PlayerState findPlayerState(String playerId) {
        if (playerStates == null) {
            return null;
        }
        return playerStates.stream()
                .filter(ps -> playerId.equals(ps.getId()))
                .findFirst()
                .orElse(null);
    }
}

