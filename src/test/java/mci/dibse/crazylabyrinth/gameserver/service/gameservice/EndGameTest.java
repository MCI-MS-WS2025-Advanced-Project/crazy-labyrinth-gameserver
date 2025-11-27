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
 * Tests for GameService.endGame() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GameService - End Game")
class EndGameTest {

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
    @DisplayName("Should end active game successfully")
    void endGame_ActiveGame_ShouldEndSuccessfully() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        assertTrue(gameService.isGameInProgress());

        // Act
        gameService.endGame();

        // Assert
        assertFalse(gameService.isGameInProgress());
    }

    @Test
    @DisplayName("Should not fail when ending game with no active game")
    void endGame_NoActiveGame_ShouldNotFail() {
        // Arrange
        assertFalse(gameService.isGameInProgress());

        // Act & Assert
        assertDoesNotThrow(() -> gameService.endGame());
        assertFalse(gameService.isGameInProgress());
    }

    @Test
    @DisplayName("Should not fail when called multiple times")
    void endGame_CalledMultipleTimes_ShouldNotFail() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);

        // Act & Assert
        assertDoesNotThrow(() -> {
            gameService.endGame();
            gameService.endGame();
            gameService.endGame();
        });
        assertFalse(gameService.isGameInProgress());
    }

    @Test
    @DisplayName("Should allow new game to start after ending")
    void endGame_ShouldAllowNewGameToStart() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        gameService.endGame();
        assertFalse(gameService.isGameInProgress());

        // Act
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);

        // Assert
        assertTrue(gameService.isGameInProgress());
    }

    @Test
    @DisplayName("Should reset game state after ending")
    void endGame_ShouldResetGameState() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        assertTrue(gameService.isGameInProgress());

        // Act
        gameService.endGame();

        // Assert
        assertFalse(gameService.isGameInProgress());
        // Game should be in clean state for next game
    }
}

