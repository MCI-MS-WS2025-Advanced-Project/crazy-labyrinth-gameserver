package mci.dibse.crazylabyrinth.gameserver.service.gameservice;

import mci.dibse.crazylabyrinth.gameserver.model.BoardSize;
import mci.dibse.crazylabyrinth.gameserver.service.GameService;
import mci.dibse.crazylabyrinth.gameserver.service.GameServiceImpl;
import mci.dibse.crazylabyrinth.gameserver.service.EventMessageService;
import mci.dibse.crazylabyrinth.gameserver.service.PathfindingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for GameService.isGameInProgress() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GameService - Is Game In Progress")
class IsGameInProgressTest {

    @Mock
    private EventMessageService messageService;

    @Mock
    private PathfindingService pathfindingService;

    private GameService gameService;

    @BeforeEach
    void setUp() {
        gameService = new GameServiceImpl(messageService, pathfindingService);
    }

    @Test
    @DisplayName("Should return false when game is in initial state")
    void isGameInProgress_InitialState_ShouldReturnFalse() {
        // Act & Assert
        assertFalse(gameService.isGameInProgress());
    }

    @Test
    @DisplayName("Should return true after game has started")
    void isGameInProgress_AfterGameStart_ShouldReturnTrue() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);

        // Act & Assert
        assertTrue(gameService.isGameInProgress());
    }

    @Test
    @DisplayName("Should return false after game has ended")
    void isGameInProgress_AfterGameEnd_ShouldReturnFalse() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        gameService.endGame();

        // Act & Assert
        assertFalse(gameService.isGameInProgress());
    }

    @Test
    @DisplayName("Should reflect current state through multiple start-end cycles")
    void isGameInProgress_MultipleStartEndCycles_ShouldReflectCurrentState() {
        // Act & Assert
        assertFalse(gameService.isGameInProgress());

        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        assertTrue(gameService.isGameInProgress());

        gameService.endGame();
        assertFalse(gameService.isGameInProgress());

        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        assertTrue(gameService.isGameInProgress());
    }

    @Test
    @DisplayName("Should stay false when endGame is called multiple times")
    void isGameInProgress_MultipleEndCalls_ShouldStayFalse() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        gameService.endGame();

        // Act
        gameService.endGame();
        gameService.endGame();

        // Assert
        assertFalse(gameService.isGameInProgress());
    }
}

