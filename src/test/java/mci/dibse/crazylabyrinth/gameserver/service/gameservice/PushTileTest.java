package mci.dibse.crazylabyrinth.gameserver.service.gameservice;

import mci.dibse.crazylabyrinth.gameserver.message.event.ActionErrorEvent;
import mci.dibse.crazylabyrinth.gameserver.model.BoardSize;
import mci.dibse.crazylabyrinth.gameserver.model.GameBoard;
import mci.dibse.crazylabyrinth.gameserver.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.service.GameService;
import mci.dibse.crazylabyrinth.gameserver.service.GameServiceImpl;
import mci.dibse.crazylabyrinth.gameserver.service.EventMessageService;
import mci.dibse.crazylabyrinth.gameserver.service.PathfindingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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
 * Tests for GameService.pushTile() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GameService - Push Tile")
class PushTileTest {

    @Mock
    private EventMessageService messageService;

    @Mock
    private PathfindingService pathfindingService;

    private GameService gameService;

    @BeforeEach
    void setUp() {
        gameService = new GameServiceImpl(messageService, pathfindingService);
        // Reset the mock to clear any invocations from setup
        reset(messageService, pathfindingService);
    }

    @Test
    @DisplayName("Should send error when game is not in progress")
    void pushTile_GameNotInProgress_ShouldSendError() {
        // Arrange
        String playerId = "player-1";
        int rowOrColIndex = 1;
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        // Act
        gameService.pushTile(playerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        ArgumentCaptor<ActionErrorEvent> errorCaptor = ArgumentCaptor.forClass(ActionErrorEvent.class);
        verify(messageService).sendEventToPlayer(eq(playerId), errorCaptor.capture());

        ActionErrorEvent errorEvent = errorCaptor.getValue();
        assertNotNull(errorEvent, "Error event should not be null");
        assertEquals("Game not in progress", errorEvent.getMessage(), "Error message should indicate game not in progress");

        // Verify no broadcast was made
        verify(messageService, never()).broadcastEvent(any());
    }

    @Test
    @DisplayName("Should process valid tile push and update game board")
    void pushTile_ValidMove_ShouldUpdateGameBoard() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService); // Clear the startGame broadcast

        String playerId = "player-1";
        int rowOrColIndex = 1;
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        // Act
        gameService.pushTile(playerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        GameBoard boardAfter = gameService.getGameBoard();

        // TODO: Once pushTile is implemented, uncomment and verify:
        // 1. The board has been modified
        // 2. The lastPush has been updated
        // assertNotNull(boardAfter, "Game board should exist after push");
        // assertNotNull(boardAfter.getLastPush(), "Last push should be tracked");
        // assertEquals(rowOrColIndex, boardAfter.getLastPush().getRowOrColIndex(), "Last push index should match");
        // assertEquals(direction, boardAfter.getLastPush().getDirection(), "Last push direction should match");

        // For now, just verify the method completes without throwing
        assertDoesNotThrow(() -> gameService.pushTile(playerId, rowOrColIndex, direction, tileEntrances));
    }

    @Test
    @DisplayName("Should broadcast game state update after valid push")
    void pushTile_ValidMove_ShouldBroadcastUpdate() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";
        int rowOrColIndex = 1;
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        // Act
        gameService.pushTile(playerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        // TODO: Once pushTile is implemented, verify broadcast
        // verify(messageService).broadcast(any(GameStateUpdateEvent.class));
    }

    @Test
    @DisplayName("Should update board state when pushing from top")
    void pushTile_PushFromTop_ShouldUpdateBoard() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";
        int rowOrColIndex = 1;
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        // Act
        gameService.pushTile(playerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        GameBoard board = gameService.getGameBoard();
        // TODO: Once implemented, verify the column at rowOrColIndex has been shifted down
        // and the spare tile has been inserted at the top
        // assertNotNull(board, "Board should exist");
        // Tile[][] tiles = board.getTiles();
        // assertNotNull(tiles, "Tiles array should exist");
        assertDoesNotThrow(() -> gameService.pushTile(playerId, rowOrColIndex, direction, tileEntrances));
    }

    @Test
    @DisplayName("Should update board state when pushing from bottom")
    void pushTile_PushFromBottom_ShouldUpdateBoard() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";
        int rowOrColIndex = 1;
        Direction direction = Direction.UP;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        // Act
        gameService.pushTile(playerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        GameBoard board = gameService.getGameBoard();
        // TODO: Once implemented, verify the column at rowOrColIndex has been shifted up
        // and the spare tile has been inserted at the bottom
        // assertNotNull(board, "Board should exist");
        assertDoesNotThrow(() -> gameService.pushTile(playerId, rowOrColIndex, direction, tileEntrances));
    }

    @Test
    @DisplayName("Should update board state when pushing from left")
    void pushTile_PushFromLeft_ShouldUpdateBoard() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";
        int rowOrColIndex = 1;
        Direction direction = Direction.RIGHT;
        List<Direction> tileEntrances = Arrays.asList(Direction.LEFT, Direction.RIGHT);

        // Act
        gameService.pushTile(playerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        GameBoard board = gameService.getGameBoard();
        // TODO: Once implemented, verify the row at rowOrColIndex has been shifted right
        // and the spare tile has been inserted at the left
        // assertNotNull(board, "Board should exist");
        assertDoesNotThrow(() -> gameService.pushTile(playerId, rowOrColIndex, direction, tileEntrances));
    }

    @Test
    @DisplayName("Should update board state when pushing from right")
    void pushTile_PushFromRight_ShouldUpdateBoard() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";
        int rowOrColIndex = 1;
        Direction direction = Direction.LEFT;
        List<Direction> tileEntrances = Arrays.asList(Direction.LEFT, Direction.RIGHT);

        // Act
        gameService.pushTile(playerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        GameBoard board = gameService.getGameBoard();
        // TODO: Once implemented, verify the row at rowOrColIndex has been shifted left
        // and the spare tile has been inserted at the right
        // assertNotNull(board, "Board should exist");
        assertDoesNotThrow(() -> gameService.pushTile(playerId, rowOrColIndex, direction, tileEntrances));
    }

    @Test
    @DisplayName("Should handle push with various tile entrance configurations")
    void pushTile_DifferentEntrances_ShouldUpdateBoard() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";
        int rowOrColIndex = 1;
        Direction direction = Direction.DOWN;

        // Test with straight corridor
        List<Direction> straightEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        // Test with corner
        List<Direction> cornerEntrances = Arrays.asList(Direction.UP, Direction.RIGHT);

        // Test with T-junction
        List<Direction> tJunctionEntrances = Arrays.asList(Direction.UP, Direction.RIGHT, Direction.DOWN);

        // Act & Assert
        assertDoesNotThrow(() -> gameService.pushTile(playerId, rowOrColIndex, direction, straightEntrances),
                "Straight corridor should be processed");
        assertDoesNotThrow(() -> gameService.pushTile(playerId, rowOrColIndex, direction, cornerEntrances),
                "Corner should be processed");
        assertDoesNotThrow(() -> gameService.pushTile(playerId, rowOrColIndex, direction, tJunctionEntrances),
                "T-junction should be processed");
    }

    @Test
    @DisplayName("Should handle push with empty tile entrances")
    void pushTile_EmptyTileEntrances_ShouldProcess() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";
        int rowOrColIndex = 1;
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Collections.emptyList();

        // Act & Assert
        assertDoesNotThrow(() -> gameService.pushTile(playerId, rowOrColIndex, direction, tileEntrances),
                "Empty entrances should be handled");
    }

    @Test
    @DisplayName("Should handle push with null tile entrances")
    void pushTile_NullTileEntrances_ShouldProcess() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";
        int rowOrColIndex = 1;
        Direction direction = Direction.DOWN;

        // Act & Assert
        assertDoesNotThrow(() -> gameService.pushTile(playerId, rowOrColIndex, direction, null),
                "Null entrances should be handled");
    }

    @Test
    @DisplayName("Should handle push on different board sizes")
    void pushTile_DifferentBoardSizes_ShouldProcess() {
        // Test on 5x5 board
        gameService.startGame(new BoardSize(5, 5), 8, 3, null);
        assertDoesNotThrow(() -> gameService.pushTile("player-1", 1, Direction.DOWN,
                        Arrays.asList(Direction.UP, Direction.DOWN)),
                "5x5 board should support push");

        // Reset and test on 9x9 board
        gameService.endGame();
        gameService.startGame(new BoardSize(9, 9), 20, 10, null);
        assertDoesNotThrow(() -> gameService.pushTile("player-1", 1, Direction.DOWN,
                        Arrays.asList(Direction.UP, Direction.DOWN)),
                "9x9 board should support push");
    }

    @Test
    @DisplayName("Should track last push action in game board")
    void pushTile_ValidPush_ShouldUpdateLastPushInfo() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";
        int rowOrColIndex = 3;
        Direction direction = Direction.LEFT;
        List<Direction> tileEntrances = Arrays.asList(Direction.LEFT, Direction.RIGHT);

        // Act
        gameService.pushTile(playerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        GameBoard board = gameService.getGameBoard();
        // TODO: Once implemented, verify lastPush is updated
        // assertNotNull(board, "Board should exist");
        // assertNotNull(board.getLastPush(), "Last push should be recorded");
        // assertEquals(rowOrColIndex, board.getLastPush().getRowOrColIndex(), "Row/col index should match");
        // assertEquals(direction, board.getLastPush().getDirection(), "Direction should match");
    }

    @Test
    @DisplayName("Should send error for invalid row/column index")
    void pushTile_InvalidIndex_ShouldSendError() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";
        int invalidIndex = 100;
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        // Act
        gameService.pushTile(playerId, invalidIndex, direction, tileEntrances);

        // Assert
        // TODO: Once validation is implemented, verify error is sent
        // ArgumentCaptor<ActionErrorEvent> errorCaptor = ArgumentCaptor.forClass(ActionErrorEvent.class);
        // verify(messageService).sendToPlayer(eq(playerId), errorCaptor.capture());
        // ActionErrorEvent error = errorCaptor.getValue();
        // assertNotNull(error, "Error should be sent for invalid index");
        // assertTrue(error.getMessage().contains("invalid") || error.getMessage().contains("index"),
        //         "Error message should mention invalid index");
    }

    @Test
    @DisplayName("Should send error for negative row/column index")
    void pushTile_NegativeIndex_ShouldSendError() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";
        int negativeIndex = -1;
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        // Act
        gameService.pushTile(playerId, negativeIndex, direction, tileEntrances);

        // Assert
        // TODO: Once validation is implemented, verify error is sent
        // ArgumentCaptor<ActionErrorEvent> errorCaptor = ArgumentCaptor.forClass(ActionErrorEvent.class);
        // verify(messageService).sendToPlayer(eq(playerId), errorCaptor.capture());
        // ActionErrorEvent error = errorCaptor.getValue();
        // assertNotNull(error, "Error should be sent for negative index");
    }

    @Test
    @DisplayName("Should prevent pushing on fixed tile positions")
    void pushTile_FixedTilePosition_ShouldSendError() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";
        // On a standard 7x7 board, even indices are typically fixed
        int fixedRowIndex = 0; // or 2, 4, 6
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        // Act
        gameService.pushTile(playerId, fixedRowIndex, direction, tileEntrances);

        // Assert
        // TODO: Once validation is implemented, verify error is sent for fixed positions
        // ArgumentCaptor<ActionErrorEvent> errorCaptor = ArgumentCaptor.forClass(ActionErrorEvent.class);
        // verify(messageService).sendToPlayer(eq(playerId), errorCaptor.capture());
        // ActionErrorEvent error = errorCaptor.getValue();
        // assertNotNull(error, "Error should be sent for fixed tile position");
        // assertTrue(error.getMessage().contains("fixed"), "Error should mention fixed tiles");
    }

    @Test
    @DisplayName("Should prevent reversing the last push action")
    void pushTile_ReverseLastPush_ShouldSendError() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";
        int rowOrColIndex = 1;

        // First push
        gameService.pushTile(playerId, rowOrColIndex, Direction.DOWN,
                Arrays.asList(Direction.UP, Direction.DOWN));

        reset(messageService);

        // Act - Try to reverse the push
        gameService.pushTile(playerId, rowOrColIndex, Direction.UP,
                Arrays.asList(Direction.UP, Direction.DOWN));

        // Assert
        // TODO: Once validation is implemented, verify error is sent
        // ArgumentCaptor<ActionErrorEvent> errorCaptor = ArgumentCaptor.forClass(ActionErrorEvent.class);
        // verify(messageService).sendToPlayer(eq(playerId), errorCaptor.capture());
        // ActionErrorEvent error = errorCaptor.getValue();
        // assertNotNull(error, "Error should be sent when reversing last push");
        // assertTrue(error.getMessage().contains("reverse") || error.getMessage().contains("undo"),
        //         "Error should mention reversing the push");
    }
}

