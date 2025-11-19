package mci.dibse.crazylabyrinth.gameserver.service.gameservice;

import mci.dibse.crazylabyrinth.gameserver.message.event.GameStartedEvent;
import mci.dibse.crazylabyrinth.gameserver.model.BoardSize;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests for GameService.startGame() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GameService - Start Game")
class StartGameTest {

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
    @DisplayName("Should start game with valid parameters")
    void startGame_ValidParameters_ShouldStartGame() {
        // Arrange
        BoardSize boardSize = new BoardSize(7, 7);
        int treasureCardCount = 12;
        int totalBonusCount = 5;
        Integer gameDurationInSeconds = 600;

        // Act
        gameService.startGame(boardSize, treasureCardCount, totalBonusCount, gameDurationInSeconds);

        // Assert
        assertTrue(gameService.isGameInProgress());
        verify(messageService).broadcastEvent(any(GameStartedEvent.class));
    }

    @Test
    @DisplayName("Should start game with minimal parameters")
    void startGame_MinimalParameters_ShouldStartGame() {
        // Arrange
        BoardSize boardSize = new BoardSize(7, 7);
        int treasureCardCount = 12;
        int totalBonusCount = 0;
        Integer gameDurationInSeconds = null;

        // Act
        gameService.startGame(boardSize, treasureCardCount, totalBonusCount, gameDurationInSeconds);

        // Assert
        assertTrue(gameService.isGameInProgress());
        verify(messageService).broadcastEvent(any(GameStartedEvent.class));
    }

    @Test
    @DisplayName("Should start game with small board")
    void startGame_SmallBoard_ShouldStartGame() {
        // Arrange
        BoardSize boardSize = new BoardSize(5, 5);
        int treasureCardCount = 8;
        int totalBonusCount = 3;

        // Act
        gameService.startGame(boardSize, treasureCardCount, totalBonusCount, null);

        // Assert
        assertTrue(gameService.isGameInProgress());
    }

    @Test
    @DisplayName("Should start game with large board")
    void startGame_LargeBoard_ShouldStartGame() {
        // Arrange
        BoardSize boardSize = new BoardSize(9, 9);
        int treasureCardCount = 20;
        int totalBonusCount = 10;

        // Act
        gameService.startGame(boardSize, treasureCardCount, totalBonusCount, null);

        // Assert
        assertTrue(gameService.isGameInProgress());
    }

    @Test
    @DisplayName("Should not start again when game is already in progress")
    void startGame_AlreadyInProgress_ShouldNotStartAgain() {
        // Arrange
        BoardSize boardSize = new BoardSize(7, 7);
        gameService.startGame(boardSize, 12, 5, null);
        reset(messageService);

        // Act
        gameService.startGame(boardSize, 12, 5, null);

        // Assert
        verify(messageService, never()).broadcastEvent(any(GameStartedEvent.class));
    }

    @Test
    @DisplayName("Should start game with zero treasures")
    void startGame_WithZeroTreasures_ShouldStartGame() {
        // Arrange
        BoardSize boardSize = new BoardSize(7, 7);
        int treasureCardCount = 0;
        int totalBonusCount = 5;

        // Act
        gameService.startGame(boardSize, treasureCardCount, totalBonusCount, null);

        // Assert
        assertTrue(gameService.isGameInProgress());
    }

    @Test
    @DisplayName("Should start game with zero bonuses")
    void startGame_WithZeroBonuses_ShouldStartGame() {
        // Arrange
        BoardSize boardSize = new BoardSize(7, 7);
        int treasureCardCount = 12;
        int totalBonusCount = 0;

        // Act
        gameService.startGame(boardSize, treasureCardCount, totalBonusCount, null);

        // Assert
        assertTrue(gameService.isGameInProgress());
    }

    @Test
    @DisplayName("Should start game with long duration")
    void startGame_WithLongDuration_ShouldStartGame() {
        // Arrange
        BoardSize boardSize = new BoardSize(7, 7);
        int treasureCardCount = 12;
        int totalBonusCount = 5;
        Integer gameDurationInSeconds = 3600; // 1 hour

        // Act
        gameService.startGame(boardSize, treasureCardCount, totalBonusCount, gameDurationInSeconds);

        // Assert
        assertTrue(gameService.isGameInProgress());
    }

    @Test
    @DisplayName("Should start game with short duration")
    void startGame_WithShortDuration_ShouldStartGame() {
        // Arrange
        BoardSize boardSize = new BoardSize(7, 7);
        int treasureCardCount = 12;
        int totalBonusCount = 5;
        Integer gameDurationInSeconds = 60; // 1 minute

        // Act
        gameService.startGame(boardSize, treasureCardCount, totalBonusCount, gameDurationInSeconds);

        // Assert
        assertTrue(gameService.isGameInProgress());
    }

    @Test
    @DisplayName("Should broadcast GameStartedEvent when starting game")
    void startGame_ShouldBroadcastGameStartedEvent() {
        // Arrange
        BoardSize boardSize = new BoardSize(7, 7);
        ArgumentCaptor<GameStartedEvent> eventCaptor = ArgumentCaptor.forClass(GameStartedEvent.class);

        // Act
        gameService.startGame(boardSize, 12, 5, 600);

        // Assert
        verify(messageService).broadcastEvent(eventCaptor.capture());
        GameStartedEvent event = eventCaptor.getValue();
        assertNotNull(event);
    }
}
