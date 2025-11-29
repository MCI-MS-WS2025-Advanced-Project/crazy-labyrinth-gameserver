package mci.dibse.crazylabyrinth.gameserver.service.gameservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event.GameOverEvent;
import mci.dibse.crazylabyrinth.gameserver.model.BoardSize;
import mci.dibse.crazylabyrinth.gameserver.model.GameBoard;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerGameStats;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerInfo;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerState;
import mci.dibse.crazylabyrinth.gameserver.model.RankingEntry;
import mci.dibse.crazylabyrinth.gameserver.service.*;
import mci.dibse.crazylabyrinth.gameserver.utils.TestDataFactory;
import mci.dibse.crazylabyrinth.gameserver.validation.UseCaseValidationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for GameService.endGame() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GameService - End Game")
class EndGameTest {

    @Mock private EventMessageService eventMessageService;

    @Mock private PathFindingService pathfindingService;

    @Mock private UseCaseValidationService useCaseValidationService;

    @Mock private GameBoardManagementService gameBoardManagementService;

    @Mock private PlayerStateManagementService playerStateManagementService;

    @Mock private LobbyService lobbyService;

    @Mock private TurnManagementService turnManagementService;

    @Mock private RankingService rankingService;

    @Mock private GameTimerServiceImpl gameTimerService;

    private GameService gameService;

    @BeforeEach
    void setUp() {
        gameService =
                new GameServiceImpl(
                        eventMessageService,
                        pathfindingService,
                        useCaseValidationService,
                        gameBoardManagementService,
                        playerStateManagementService,
                        lobbyService,
                        turnManagementService,
                        rankingService,
                        gameTimerService);
    }

    @Test
    @DisplayName("Should end game successfully when game is in progress")
    void endGame_GameInProgress_ShouldEndSuccessfully() {
        // Arrange
        BoardSize boardSize = new BoardSize(7, 7);
        GameBoard mockBoard = mock(GameBoard.class);
        List<PlayerInfo> lobbyPlayers = TestDataFactory.createPlayerList(2);
        List<PlayerState> mockPlayerStates = createMockPlayerStates(2);
        List<RankingEntry> mockRankings = createMockRankings(2);

        when(gameBoardManagementService.initializeBoard(anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(mockBoard);
        when(gameBoardManagementService.getAllTreasures(any())).thenReturn(new ArrayList<>());
        when(lobbyService.getAllPlayers()).thenReturn(lobbyPlayers);
        when(playerStateManagementService.initializePlayerStates(any(), any(), any()))
                .thenReturn(mockPlayerStates);
        when(rankingService.calculateRankings(any(), isNull())).thenReturn(mockRankings);

        gameService.startGame(boardSize, 10, 5, null);

        // Act
        gameService.endGame();

        // Assert
        assertFalse(gameService.isGameInProgress());
        assertNull(gameService.getGameBoard());
        assertNull(gameService.getPlayerStates());

        ArgumentCaptor<GameOverEvent> eventCaptor = ArgumentCaptor.forClass(GameOverEvent.class);
        verify(eventMessageService, atLeastOnce()).broadcastEvent(eventCaptor.capture());

        GameOverEvent gameOverEvent =
                eventCaptor.getAllValues().stream()
                        .filter(event -> event instanceof GameOverEvent)
                        .findFirst()
                        .orElse(null);

        assertNotNull(gameOverEvent);
        assertNull(gameOverEvent.getWinnerId());
        assertEquals(mockRankings, gameOverEvent.getRanking());

        verify(turnManagementService).reset();
        verify(gameTimerService).stopTimer();
    }

    @Test
    @DisplayName("Should not end game when no game is in progress")
    void endGame_NoGameInProgress_ShouldNotEndGame() {
        // Act
        gameService.endGame();

        // Assert
        assertFalse(gameService.isGameInProgress());
        verify(eventMessageService, never()).broadcastEvent(any(GameOverEvent.class));
        verify(turnManagementService, never()).reset();
    }

    @Test
    @DisplayName("Should calculate rankings correctly when ending game")
    void endGame_WithPlayers_ShouldCalculateRankings() {
        // Arrange
        BoardSize boardSize = new BoardSize(7, 7);
        GameBoard mockBoard = mock(GameBoard.class);
        List<PlayerInfo> lobbyPlayers = TestDataFactory.createPlayerList(3);
        List<PlayerState> mockPlayerStates = createMockPlayerStates(3);
        List<RankingEntry> mockRankings = createMockRankings(3);

        when(gameBoardManagementService.initializeBoard(anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(mockBoard);
        when(gameBoardManagementService.getAllTreasures(any())).thenReturn(new ArrayList<>());
        when(lobbyService.getAllPlayers()).thenReturn(lobbyPlayers);
        when(playerStateManagementService.initializePlayerStates(any(), any(), any()))
                .thenReturn(mockPlayerStates);
        when(rankingService.calculateRankings(any(), isNull())).thenReturn(mockRankings);

        gameService.startGame(boardSize, 10, 5, null);

        // Act
        gameService.endGame();

        // Assert
        verify(rankingService).calculateRankings(mockPlayerStates, null);
        assertFalse(gameService.isGameInProgress());
    }

    @Test
    @DisplayName("Should stop game timer when ending game")
    void endGame_WithTimer_ShouldStopTimer() {
        // Arrange
        BoardSize boardSize = new BoardSize(7, 7);
        GameBoard mockBoard = mock(GameBoard.class);
        List<PlayerInfo> lobbyPlayers = TestDataFactory.createPlayerList(2);
        List<PlayerState> mockPlayerStates = createMockPlayerStates(2);

        when(gameBoardManagementService.initializeBoard(anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(mockBoard);
        when(gameBoardManagementService.getAllTreasures(any())).thenReturn(new ArrayList<>());
        when(lobbyService.getAllPlayers()).thenReturn(lobbyPlayers);
        when(playerStateManagementService.initializePlayerStates(any(), any(), any()))
                .thenReturn(mockPlayerStates);
        when(rankingService.calculateRankings(any(), isNull())).thenReturn(new ArrayList<>());

        gameService.startGame(boardSize, 10, 5, 300);

        // Act
        gameService.endGame();

        // Assert
        verify(gameTimerService).stopTimer();
    }

    @Test
    @DisplayName("Should reset turn management when ending game")
    void endGame_GameInProgress_ShouldResetTurnManagement() {
        // Arrange
        BoardSize boardSize = new BoardSize(7, 7);
        GameBoard mockBoard = mock(GameBoard.class);
        List<PlayerInfo> lobbyPlayers = TestDataFactory.createPlayerList(2);
        List<PlayerState> mockPlayerStates = createMockPlayerStates(2);

        when(gameBoardManagementService.initializeBoard(anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(mockBoard);
        when(gameBoardManagementService.getAllTreasures(any())).thenReturn(new ArrayList<>());
        when(lobbyService.getAllPlayers()).thenReturn(lobbyPlayers);
        when(playerStateManagementService.initializePlayerStates(any(), any(), any()))
                .thenReturn(mockPlayerStates);
        when(rankingService.calculateRankings(any(), isNull())).thenReturn(new ArrayList<>());

        gameService.startGame(boardSize, 10, 5, null);

        // Act
        gameService.endGame();

        // Assert
        verify(turnManagementService).reset();
    }

    @Test
    @DisplayName("Should handle empty player list when ending game")
    void endGame_NoPlayers_ShouldHandleGracefully() {
        // Arrange
        BoardSize boardSize = new BoardSize(7, 7);
        GameBoard mockBoard = mock(GameBoard.class);
        List<PlayerInfo> lobbyPlayers = new ArrayList<>();
        List<PlayerState> emptyPlayerStates = new ArrayList<>();

        when(gameBoardManagementService.initializeBoard(anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(mockBoard);
        when(gameBoardManagementService.getAllTreasures(any())).thenReturn(new ArrayList<>());
        when(lobbyService.getAllPlayers()).thenReturn(lobbyPlayers);
        when(playerStateManagementService.initializePlayerStates(any(), any(), any()))
                .thenReturn(emptyPlayerStates);

        gameService.startGame(boardSize, 10, 5, null);

        // Act
        gameService.endGame();

        // Assert
        assertFalse(gameService.isGameInProgress());
        verify(rankingService, never()).calculateRankings(any(), any());
    }

    // Helper methods

    private List<PlayerState> createMockPlayerStates(int count) {
        List<PlayerState> states = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            PlayerState state = mock(PlayerState.class);
            lenient().when(state.getId()).thenReturn("player-" + i);
            states.add(state);
        }
        return states;
    }

    private List<RankingEntry> createMockRankings(int count) {
        List<RankingEntry> rankings = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            PlayerGameStats stats = new PlayerGameStats();
            RankingEntry entry = new RankingEntry("player-" + i, i + 1, 10 - i, stats);
            rankings.add(entry);
        }
        return rankings;
    }
}
