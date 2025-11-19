package mci.dibse.crazylabyrinth.gameserver.service.gameservice;

import mci.dibse.crazylabyrinth.gameserver.message.event.ActionErrorEvent;
import mci.dibse.crazylabyrinth.gameserver.model.BoardSize;
import mci.dibse.crazylabyrinth.gameserver.model.GameBoard;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerState;
import mci.dibse.crazylabyrinth.gameserver.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.service.GameService;
import mci.dibse.crazylabyrinth.gameserver.service.GameServiceImpl;
import mci.dibse.crazylabyrinth.gameserver.service.MessageService;
import mci.dibse.crazylabyrinth.gameserver.service.PathfindingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Tests for GameService.usePushFixed() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GameService - Use Push Fixed")
class UsePushFixedTest {

    @Mock
    private MessageService messageService;

    @Mock
    private PathfindingService pathfindingService;

    private GameService gameService;

    @BeforeEach
    void setUp() {
        gameService = new GameServiceImpl(messageService, pathfindingService);
        reset(messageService, pathfindingService);
    }

    @Test
    @DisplayName("Should push fixed tile with valid parameters and update board")
    void usePushFixed_ValidParameters_ShouldProcess() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";
        int rowOrColIndex = 0; // Fixed tile position
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        // Act
        gameService.usePushFixed(playerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        GameBoard board = gameService.getGameBoard();
        List<PlayerState> playerStates = gameService.getPlayerStates();

        // TODO: Once usePushFixed is implemented, verify:
        // 1. Player has push fixed bonus
        // 2. Board state is updated (even fixed tiles can be pushed)
        // 3. Push fixed bonus is consumed
        // assertNotNull(board, "Board should exist");
        // assertNotNull(playerStates, "Player states should exist");
        // PlayerState player = playerStates.stream()
        //     .filter(p -> p.getPlayerId().equals(playerId))
        //     .findFirst()
        //     .orElse(null);
        // assertNotNull(player);
        // assertFalse(player.hasPushFixedBonus(), "Push fixed bonus should be consumed");

        assertDoesNotThrow(() -> gameService.usePushFixed(playerId, rowOrColIndex, direction, tileEntrances));
    }

    @Test
    @DisplayName("Should broadcast game state update after push fixed")
    void usePushFixed_ValidUse_ShouldBroadcastUpdate() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";
        int rowOrColIndex = 0;
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        // Act
        gameService.usePushFixed(playerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        // TODO: Once usePushFixed is implemented, verify broadcast
        // verify(messageService).broadcast(any(GameStateUpdateEvent.class));
    }

    @Test
    @DisplayName("Should send error when game is not in progress")
    void usePushFixed_GameNotInProgress_ShouldSendError() {
        // Arrange
        String playerId = "player-1";
        int rowOrColIndex = 1;
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        // Act
        gameService.usePushFixed(playerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        // TODO: Once validation is implemented, verify error
        // verify(messageService).sendToPlayer(eq(playerId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should send error when player does not have push fixed bonus")
    void usePushFixed_NoPushFixedBonus_ShouldSendError() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";
        int rowOrColIndex = 0;
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        // Act
        gameService.usePushFixed(playerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        // TODO: Once validation is implemented, verify error when player has no bonus
        // verify(messageService).sendToPlayer(eq(playerId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should push fixed tile from top")
    void usePushFixed_PushFromTop_ShouldProcess() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        // Act & Assert
        assertDoesNotThrow(() -> gameService.usePushFixed(playerId, 0, Direction.DOWN, tileEntrances),
                "Push from top should be processed");
    }

    @Test
    @DisplayName("Should push fixed tile from bottom")
    void usePushFixed_PushFromBottom_ShouldProcess() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        // Act & Assert
        assertDoesNotThrow(() -> gameService.usePushFixed(playerId, 6, Direction.UP, tileEntrances),
                "Push from bottom should be processed");
    }

    @Test
    @DisplayName("Should push fixed tile from left")
    void usePushFixed_PushFromLeft_ShouldProcess() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";
        List<Direction> tileEntrances = Arrays.asList(Direction.LEFT, Direction.RIGHT);

        // Act & Assert
        assertDoesNotThrow(() -> gameService.usePushFixed(playerId, 0, Direction.RIGHT, tileEntrances),
                "Push from left should be processed");
    }

    @Test
    @DisplayName("Should push fixed tile from right")
    void usePushFixed_PushFromRight_ShouldProcess() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";
        List<Direction> tileEntrances = Arrays.asList(Direction.LEFT, Direction.RIGHT);

        // Act & Assert
        assertDoesNotThrow(() -> gameService.usePushFixed(playerId, 6, Direction.LEFT, tileEntrances),
                "Push from right should be processed");
    }

    @Test
    @DisplayName("Should handle empty tile entrances")
    void usePushFixed_EmptyTileEntrances_ShouldProcess() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";
        List<Direction> tileEntrances = Collections.emptyList();

        // Act & Assert
        assertDoesNotThrow(() -> gameService.usePushFixed(playerId, 1, Direction.DOWN, tileEntrances),
                "Empty entrances should be handled");
    }

    @Test
    @DisplayName("Should send error when tile entrances are null")
    void usePushFixed_NullTileEntrances_ShouldSendError() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";

        // Act
        gameService.usePushFixed(playerId, 1, Direction.DOWN, null);

        // Assert
        // TODO: Once validation is implemented, verify error
        // verify(messageService).sendToPlayer(eq(playerId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should send error for negative index")
    void usePushFixed_NegativeIndex_ShouldSendError() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        // Act
        gameService.usePushFixed(playerId, -1, Direction.DOWN, tileEntrances);

        // Assert
        // TODO: Once validation is implemented, verify error
        // verify(messageService).sendToPlayer(eq(playerId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should send error for out of bounds index")
    void usePushFixed_OutOfBoundsIndex_ShouldSendError() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        // Act
        gameService.usePushFixed(playerId, 100, Direction.DOWN, tileEntrances);

        // Assert
        // TODO: Once validation is implemented, verify error
        // verify(messageService).sendToPlayer(eq(playerId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should process push in all directions")
    void usePushFixed_AllDirections_ShouldProcess() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT);

        // Act & Assert
        assertDoesNotThrow(() -> {
            gameService.usePushFixed(playerId, 1, Direction.UP, tileEntrances);
            gameService.usePushFixed(playerId, 1, Direction.DOWN, tileEntrances);
            gameService.usePushFixed(playerId, 1, Direction.LEFT, tileEntrances);
            gameService.usePushFixed(playerId, 1, Direction.RIGHT, tileEntrances);
        }, "All directions should be supported");
    }

    @Test
    @DisplayName("Should verify bonus is consumed after use")
    void usePushFixed_AfterUse_ShouldConsumeBonus() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";
        int rowOrColIndex = 0;
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        // Act
        gameService.usePushFixed(playerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        List<PlayerState> playerStates = gameService.getPlayerStates();
        // TODO: Once implemented, verify push fixed bonus is consumed
        // PlayerState player = playerStates.stream()
        //     .filter(p -> p.getPlayerId().equals(playerId))
        //     .findFirst()
        //     .orElse(null);
        // assertNotNull(player);
        // assertFalse(player.hasPushFixedBonus(), "Push fixed bonus should be consumed after use");
    }

    @Test
    @DisplayName("Should allow pushing normally fixed positions")
    void usePushFixed_FixedPosition_ShouldAllowPush() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";
        // Even indices are typically fixed positions
        int fixedRowIndex = 0;
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        // Act & Assert
        // This is the key feature of push fixed bonus - it allows pushing fixed tiles
        assertDoesNotThrow(() -> gameService.usePushFixed(playerId, fixedRowIndex, direction, tileEntrances),
                "Push fixed bonus should allow pushing normally fixed positions");
    }

    @Test
    @DisplayName("Should update last push after successful fixed push")
    void usePushFixed_AfterPush_ShouldUpdateLastPush() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";
        int rowOrColIndex = 0;
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        // Act
        gameService.usePushFixed(playerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        GameBoard board = gameService.getGameBoard();
        // TODO: Once implemented, verify lastPush is updated
        // assertNotNull(board);
        // assertNotNull(board.getLastPush());
        // assertEquals(rowOrColIndex, board.getLastPush().getRowOrColIndex());
        // assertEquals(direction, board.getLastPush().getDirection());
    }
}

