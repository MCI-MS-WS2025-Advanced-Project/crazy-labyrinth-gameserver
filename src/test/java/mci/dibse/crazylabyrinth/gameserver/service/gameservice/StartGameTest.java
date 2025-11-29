package mci.dibse.crazylabyrinth.gameserver.service.gameservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event.GameStartedEvent;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event.PlayerTurnEvent;
import mci.dibse.crazylabyrinth.gameserver.model.*;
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
 * Tests for GameService.startGame() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GameService - Start Game")
class StartGameTest {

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
    @DisplayName("Should start game successfully with valid parameters")
    void startGame_ValidParameters_ShouldStartSuccessfully() {
        // Arrange
        BoardSize boardSize = new BoardSize(7, 7);
        int treasureCardCount = 10;
        int totalBonusCount = 5;
        Integer gameDuration = null;

        GameBoard mockBoard = mock(GameBoard.class);
        Tile mockSpareTile = mock(Tile.class);
        List<Treasure> mockTreasures = createMockTreasures(treasureCardCount);
        List<PlayerInfo> lobbyPlayers = TestDataFactory.createPlayerList(2);
        List<PlayerState> mockPlayerStates = createMockPlayerStates(2);

        when(gameBoardManagementService.initializeBoard(7, 7, treasureCardCount, totalBonusCount))
                .thenReturn(mockBoard);
        when(gameBoardManagementService.getAllTreasures(mockBoard)).thenReturn(mockTreasures);
        when(mockBoard.getSpareTile()).thenReturn(mockSpareTile);
        when(lobbyService.getAllPlayers()).thenReturn(lobbyPlayers);
        when(playerStateManagementService.initializePlayerStates(
                        lobbyPlayers, mockTreasures, boardSize))
                .thenReturn(mockPlayerStates);

        // Act
        gameService.startGame(boardSize, treasureCardCount, totalBonusCount, gameDuration);

        // Assert
        assertTrue(gameService.isGameInProgress());
        assertNotNull(gameService.getGameBoard());
        assertNotNull(gameService.getPlayerStates());
        assertEquals(mockBoard, gameService.getGameBoard());
        assertEquals(mockPlayerStates, gameService.getPlayerStates());

        verify(gameBoardManagementService)
                .initializeBoard(7, 7, treasureCardCount, totalBonusCount);
        verify(playerStateManagementService)
                .initializePlayerStates(lobbyPlayers, mockTreasures, boardSize);
        verify(turnManagementService).initializeTurn(eq("player-0"), isNull());
        verify(eventMessageService).broadcastEvent(any(GameStartedEvent.class));
        verify(eventMessageService).broadcastEvent(any(PlayerTurnEvent.class));
    }

    @Test
    @DisplayName("Should start game with timer when duration is provided")
    void startGame_WithGameDuration_ShouldStartTimer() {
        // Arrange
        BoardSize boardSize = new BoardSize(7, 7);
        int treasureCardCount = 10;
        int totalBonusCount = 5;
        Integer gameDuration = 300; // 5 minutes

        GameBoard mockBoard = mock(GameBoard.class);
        Tile mockSpareTile = mock(Tile.class);
        List<Treasure> mockTreasures = createMockTreasures(treasureCardCount);
        List<PlayerInfo> lobbyPlayers = TestDataFactory.createPlayerList(2);
        List<PlayerState> mockPlayerStates = createMockPlayerStates(2);

        when(gameBoardManagementService.initializeBoard(anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(mockBoard);
        when(gameBoardManagementService.getAllTreasures(mockBoard)).thenReturn(mockTreasures);
        when(mockBoard.getSpareTile()).thenReturn(mockSpareTile);
        when(lobbyService.getAllPlayers()).thenReturn(lobbyPlayers);
        when(playerStateManagementService.initializePlayerStates(any(), any(), any()))
                .thenReturn(mockPlayerStates);

        // Act
        gameService.startGame(boardSize, treasureCardCount, totalBonusCount, gameDuration);

        // Assert
        verify(gameTimerService).startTimer(300);
        verify(turnManagementService).initializeTurn(eq("player-0"), eq(gameDuration));
    }

    @Test
    @DisplayName("Should not start game when game already in progress")
    void startGame_GameAlreadyInProgress_ShouldNotStart() {
        // Arrange
        BoardSize boardSize = new BoardSize(7, 7);
        GameBoard mockBoard = mock(GameBoard.class);
        List<Treasure> mockTreasures = createMockTreasures(10);
        List<PlayerInfo> lobbyPlayers = TestDataFactory.createPlayerList(2);
        List<PlayerState> mockPlayerStates = createMockPlayerStates(2);

        when(gameBoardManagementService.initializeBoard(anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(mockBoard);
        when(gameBoardManagementService.getAllTreasures(mockBoard)).thenReturn(mockTreasures);
        when(lobbyService.getAllPlayers()).thenReturn(lobbyPlayers);
        when(playerStateManagementService.initializePlayerStates(any(), any(), any()))
                .thenReturn(mockPlayerStates);

        gameService.startGame(boardSize, 10, 5, null);
        reset(gameBoardManagementService, playerStateManagementService, eventMessageService);

        // Act
        gameService.startGame(boardSize, 10, 5, null);

        // Assert
        verify(gameBoardManagementService, never())
                .initializeBoard(anyInt(), anyInt(), anyInt(), anyInt());
        verify(playerStateManagementService, never()).initializePlayerStates(any(), any(), any());
    }

    @Test
    @DisplayName("Should initialize first player turn correctly")
    void startGame_WithPlayers_ShouldInitializeFirstPlayerTurn() {
        // Arrange
        BoardSize boardSize = new BoardSize(7, 7);
        GameBoard mockBoard = mock(GameBoard.class);
        Tile mockSpareTile = mock(Tile.class);
        List<Treasure> mockTreasures = createMockTreasures(10);
        List<PlayerInfo> lobbyPlayers = TestDataFactory.createPlayerList(3);
        List<PlayerState> mockPlayerStates = createMockPlayerStates(3);

        when(gameBoardManagementService.initializeBoard(anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(mockBoard);
        when(gameBoardManagementService.getAllTreasures(mockBoard)).thenReturn(mockTreasures);
        when(mockBoard.getSpareTile()).thenReturn(mockSpareTile);
        when(lobbyService.getAllPlayers()).thenReturn(lobbyPlayers);
        when(playerStateManagementService.initializePlayerStates(any(), any(), any()))
                .thenReturn(mockPlayerStates);
        when(turnManagementService.getCurrentPlayerId()).thenReturn("player-0");

        // Act
        gameService.startGame(boardSize, 10, 5, null);

        // Assert
        verify(turnManagementService).initializeTurn(eq("player-0"), isNull());
        verify(eventMessageService, times(2)).broadcastEvent(any());
    }

    @Test
    @DisplayName("Should broadcast GameStartedEvent with correct data")
    void startGame_ValidParameters_ShouldBroadcastGameStartedEvent() {
        // Arrange
        BoardSize boardSize = new BoardSize(7, 7);
        GameBoard mockBoard = mock(GameBoard.class);
        List<Treasure> mockTreasures = createMockTreasures(10);
        List<PlayerInfo> lobbyPlayers = TestDataFactory.createPlayerList(2);
        List<PlayerState> mockPlayerStates = createMockPlayerStates(2);

        when(gameBoardManagementService.initializeBoard(anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(mockBoard);
        when(gameBoardManagementService.getAllTreasures(mockBoard)).thenReturn(mockTreasures);
        when(lobbyService.getAllPlayers()).thenReturn(lobbyPlayers);
        when(playerStateManagementService.initializePlayerStates(any(), any(), any()))
                .thenReturn(mockPlayerStates);

        // Act
        gameService.startGame(boardSize, 10, 5, null);

        // Assert
        ArgumentCaptor<GameStartedEvent> eventCaptor =
                ArgumentCaptor.forClass(GameStartedEvent.class);
        verify(eventMessageService, atLeastOnce()).broadcastEvent(eventCaptor.capture());

        GameStartedEvent gameStartedEvent =
                eventCaptor.getAllValues().stream()
                        .filter(event -> event instanceof GameStartedEvent)
                        .findFirst()
                        .orElse(null);

        assertNotNull(gameStartedEvent);
        assertEquals(mockBoard, gameStartedEvent.getInitialBoard());
        assertEquals(mockPlayerStates, gameStartedEvent.getPlayers());
    }

    @Test
    @DisplayName("Should handle different board sizes correctly")
    void startGame_DifferentBoardSizes_ShouldInitializeCorrectly() {
        // Arrange
        BoardSize smallBoard = new BoardSize(5, 5);
        BoardSize largeBoard = new BoardSize(9, 9);
        GameBoard mockBoard = mock(GameBoard.class);
        List<Treasure> mockTreasures = createMockTreasures(10);
        List<PlayerInfo> lobbyPlayers = TestDataFactory.createPlayerList(2);
        List<PlayerState> mockPlayerStates = createMockPlayerStates(2);

        when(gameBoardManagementService.initializeBoard(anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(mockBoard);
        when(gameBoardManagementService.getAllTreasures(mockBoard)).thenReturn(mockTreasures);
        when(lobbyService.getAllPlayers()).thenReturn(lobbyPlayers);
        when(playerStateManagementService.initializePlayerStates(any(), any(), any()))
                .thenReturn(mockPlayerStates);

        // Act - Small board
        gameService.startGame(smallBoard, 8, 3, null);

        // Assert
        verify(gameBoardManagementService).initializeBoard(5, 5, 8, 3);
        assertTrue(gameService.isGameInProgress());

        // Reset for large board test
        gameService.endGame();
        reset(gameBoardManagementService);
        when(gameBoardManagementService.initializeBoard(anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(mockBoard);
        when(gameBoardManagementService.getAllTreasures(mockBoard)).thenReturn(mockTreasures);

        // Act - Large board
        gameService.startGame(largeBoard, 15, 8, null);

        // Assert
        verify(gameBoardManagementService).initializeBoard(9, 9, 15, 8);
    }

    @Test
    @DisplayName("Should handle empty player list gracefully")
    void startGame_NoPlayers_ShouldHandleGracefully() {
        // Arrange
        BoardSize boardSize = new BoardSize(7, 7);
        GameBoard mockBoard = mock(GameBoard.class);
        List<Treasure> mockTreasures = createMockTreasures(10);
        List<PlayerInfo> emptyPlayerList = new ArrayList<>();
        List<PlayerState> emptyPlayerStates = new ArrayList<>();

        when(gameBoardManagementService.initializeBoard(anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(mockBoard);
        when(gameBoardManagementService.getAllTreasures(mockBoard)).thenReturn(mockTreasures);
        when(lobbyService.getAllPlayers()).thenReturn(emptyPlayerList);
        when(playerStateManagementService.initializePlayerStates(any(), any(), any()))
                .thenReturn(emptyPlayerStates);

        // Act
        gameService.startGame(boardSize, 10, 5, null);

        // Assert
        assertTrue(gameService.isGameInProgress());
        verify(turnManagementService, never()).initializeTurn(anyString(), any());
    }

    @Test
    @DisplayName("Should not start timer when duration is zero")
    void startGame_ZeroDuration_ShouldNotStartTimer() {
        // Arrange
        BoardSize boardSize = new BoardSize(7, 7);
        GameBoard mockBoard = mock(GameBoard.class);
        List<Treasure> mockTreasures = createMockTreasures(10);
        List<PlayerInfo> lobbyPlayers = TestDataFactory.createPlayerList(2);
        List<PlayerState> mockPlayerStates = createMockPlayerStates(2);

        when(gameBoardManagementService.initializeBoard(anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(mockBoard);
        when(gameBoardManagementService.getAllTreasures(mockBoard)).thenReturn(mockTreasures);
        when(lobbyService.getAllPlayers()).thenReturn(lobbyPlayers);
        when(playerStateManagementService.initializePlayerStates(any(), any(), any()))
                .thenReturn(mockPlayerStates);

        // Act
        gameService.startGame(boardSize, 10, 5, 0);

        // Assert
        verify(gameTimerService, never()).startTimer(anyInt());
    }

    // Helper methods

    private List<Treasure> createMockTreasures(int count) {
        List<Treasure> treasures = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Treasure treasure = mock(Treasure.class);
            lenient().when(treasure.getId()).thenReturn(i);
            treasures.add(treasure);
        }
        return treasures;
    }

    private List<PlayerState> createMockPlayerStates(int count) {
        List<PlayerState> states = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            PlayerState state = mock(PlayerState.class);
            lenient().when(state.getId()).thenReturn("player-" + i);
            states.add(state);
        }
        return states;
    }
}
