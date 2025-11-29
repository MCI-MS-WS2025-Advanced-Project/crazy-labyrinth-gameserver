package mci.dibse.crazylabyrinth.gameserver.service.gameservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event.ActionErrorEvent;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event.GameOverEvent;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event.GameStateUpdateEvent;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event.NextTreasureCardEvent;
import mci.dibse.crazylabyrinth.gameserver.model.*;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerGameStats;
import mci.dibse.crazylabyrinth.gameserver.model.ValidationResult;
import mci.dibse.crazylabyrinth.gameserver.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.model.enums.ErrorCode;
import mci.dibse.crazylabyrinth.gameserver.model.enums.TurnState;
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
 * Tests for GameService.movePawn() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GameService - Move Pawn")
class MovePawnTest {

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
    private List<PlayerState> mockPlayerStates;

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
    @DisplayName("Should move pawn successfully with valid parameters")
    void movePawn_ValidMove_ShouldMoveSuccessfully() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";
        Coordinates targetCoordinates = new Coordinates(1, 1);

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);
        turnContext.setHasPushed(true);
        turnContext.setTurnState(TurnState.WAITING_FOR_MOVE);

        Tile targetTile = mock(Tile.class);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateMovePawn(
                        eq(playerId),
                        eq(turnContext),
                        eq(playerState),
                        eq(targetCoordinates),
                        any(GameBoard.class),
                        any(UseCaseValidationService.PathValidator.class)))
                .thenReturn(ValidationResult.success());
        when(gameBoardManagementService.getTileAt(any(GameBoard.class), eq(targetCoordinates)))
                .thenReturn(targetTile);
        when(playerStateManagementService.collectTreasure(playerState, targetTile))
                .thenReturn(null);
        when(playerStateManagementService.collectBonus(playerState, targetTile)).thenReturn(null);
        when(playerStateManagementService.hasWon(playerState)).thenReturn(false);

        // Act
        gameService.movePawn(playerId, targetCoordinates);

        // Assert
        verify(playerStateManagementService).moveTo(playerState, targetCoordinates);
        assertTrue(turnContext.isHasMoved());
        verify(turnManagementService).startNextTurn(anyList(), any(Tile.class));
        verify(eventMessageService, atLeastOnce()).broadcastEvent(any(GameStateUpdateEvent.class));
    }

    @Test
    @DisplayName("Should fail when game is not in progress")
    void movePawn_GameNotInProgress_ShouldSendError() {
        // Arrange
        String playerId = "player-0";
        Coordinates targetCoordinates = new Coordinates(1, 1);

        // Act
        gameService.movePawn(playerId, targetCoordinates);

        // Assert
        ArgumentCaptor<ActionErrorEvent> errorCaptor =
                ArgumentCaptor.forClass(ActionErrorEvent.class);
        verify(eventMessageService).sendEventToPlayer(eq(playerId), errorCaptor.capture());

        ActionErrorEvent error = errorCaptor.getValue();
        assertEquals(ErrorCode.GENERAL, error.getErrorCode());
        assertTrue(error.getMessage().contains("Game not in progress"));

        verify(playerStateManagementService, never()).moveTo(any(), any());
    }

    @Test
    @DisplayName("Should fail when player not found")
    void movePawn_PlayerNotFound_ShouldSendError() {
        // Arrange
        startGameWithPlayers(2);
        String unknownPlayerId = "unknown-player";
        Coordinates targetCoordinates = new Coordinates(1, 1);

        // Act
        gameService.movePawn(unknownPlayerId, targetCoordinates);

        // Assert
        ArgumentCaptor<ActionErrorEvent> errorCaptor =
                ArgumentCaptor.forClass(ActionErrorEvent.class);
        verify(eventMessageService).sendEventToPlayer(eq(unknownPlayerId), errorCaptor.capture());

        ActionErrorEvent error = errorCaptor.getValue();
        assertEquals(ErrorCode.GENERAL, error.getErrorCode());
        assertTrue(error.getMessage().contains("Player not found"));

        verify(playerStateManagementService, never()).moveTo(any(), any());
    }

    @Test
    @DisplayName("Should fail when validation fails")
    void movePawn_ValidationFails_ShouldSendError() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";
        Coordinates targetCoordinates = new Coordinates(1, 1);

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateMovePawn(any(), any(), any(), any(), any(), any()))
                .thenReturn(ValidationResult.failure(ErrorCode.INVALID_MOVE, "Invalid move"));

        // Act
        gameService.movePawn(playerId, targetCoordinates);

        // Assert
        ArgumentCaptor<ActionErrorEvent> errorCaptor =
                ArgumentCaptor.forClass(ActionErrorEvent.class);
        verify(eventMessageService).sendEventToPlayer(eq(playerId), errorCaptor.capture());

        ActionErrorEvent error = errorCaptor.getValue();
        assertEquals(ErrorCode.INVALID_MOVE, error.getErrorCode());
        assertEquals("Invalid move", error.getMessage());

        verify(playerStateManagementService, never()).moveTo(any(), any());
    }

    @Test
    @DisplayName("Should collect treasure when moving to treasure tile")
    void movePawn_ToTreasureTile_ShouldCollectTreasure() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";
        Coordinates targetCoordinates = new Coordinates(1, 1);

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);
        turnContext.setHasPushed(true);

        Tile targetTile = mock(Tile.class);
        Treasure nextTreasure = mock(Treasure.class);
        lenient().when(nextTreasure.getId()).thenReturn(5);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateMovePawn(any(), any(), any(), any(), any(), any()))
                .thenReturn(ValidationResult.success());
        when(gameBoardManagementService.getTileAt(any(GameBoard.class), eq(targetCoordinates)))
                .thenReturn(targetTile);
        when(playerStateManagementService.collectTreasure(playerState, targetTile))
                .thenReturn(nextTreasure);
        when(playerStateManagementService.collectBonus(playerState, targetTile)).thenReturn(null);
        when(playerStateManagementService.hasWon(playerState)).thenReturn(false);

        // Act
        gameService.movePawn(playerId, targetCoordinates);

        // Assert
        verify(playerStateManagementService).collectTreasure(playerState, targetTile);

        ArgumentCaptor<NextTreasureCardEvent> treasureEventCaptor =
                ArgumentCaptor.forClass(NextTreasureCardEvent.class);
        verify(eventMessageService).sendEventToPlayer(eq(playerId), treasureEventCaptor.capture());

        NextTreasureCardEvent treasureEvent = treasureEventCaptor.getValue();
        assertEquals(nextTreasure, treasureEvent.getTreasure());
    }

    @Test
    @DisplayName("Should collect bonus when moving to bonus tile")
    void movePawn_ToBonusTile_ShouldCollectBonus() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";
        Coordinates targetCoordinates = new Coordinates(1, 1);

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);
        turnContext.setHasPushed(true);

        Tile targetTile = mock(Tile.class);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateMovePawn(any(), any(), any(), any(), any(), any()))
                .thenReturn(ValidationResult.success());
        when(gameBoardManagementService.getTileAt(any(GameBoard.class), eq(targetCoordinates)))
                .thenReturn(targetTile);
        when(playerStateManagementService.collectTreasure(playerState, targetTile))
                .thenReturn(null);
        when(playerStateManagementService.collectBonus(playerState, targetTile))
                .thenReturn(BonusType.BEAM);
        when(playerStateManagementService.hasWon(playerState)).thenReturn(false);

        // Act
        gameService.movePawn(playerId, targetCoordinates);

        // Assert
        verify(playerStateManagementService).collectBonus(playerState, targetTile);
    }

    @Test
    @DisplayName("Should trigger game win when player wins")
    void movePawn_PlayerWins_ShouldTriggerGameWin() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";
        Coordinates targetCoordinates = new Coordinates(0, 0);

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);
        turnContext.setHasPushed(true);

        Tile targetTile = mock(Tile.class);
        List<RankingEntry> mockRankings = createMockRankings(2);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateMovePawn(any(), any(), any(), any(), any(), any()))
                .thenReturn(ValidationResult.success());
        when(gameBoardManagementService.getTileAt(any(GameBoard.class), eq(targetCoordinates)))
                .thenReturn(targetTile);
        when(playerStateManagementService.collectTreasure(playerState, targetTile))
                .thenReturn(null);
        when(playerStateManagementService.collectBonus(playerState, targetTile)).thenReturn(null);
        when(playerStateManagementService.hasWon(playerState)).thenReturn(true);
        when(rankingService.calculateRankings(anyList(), eq(playerId))).thenReturn(mockRankings);

        // Act
        gameService.movePawn(playerId, targetCoordinates);

        // Assert
        verify(playerStateManagementService).hasWon(playerState);
        verify(rankingService).calculateRankings(anyList(), eq(playerId));

        ArgumentCaptor<GameOverEvent> gameOverCaptor = ArgumentCaptor.forClass(GameOverEvent.class);
        verify(eventMessageService, atLeastOnce()).broadcastEvent(gameOverCaptor.capture());

        GameOverEvent gameOverEvent =
                gameOverCaptor.getAllValues().stream()
                        .filter(event -> event instanceof GameOverEvent)
                        .findFirst()
                        .orElse(null);

        assertNotNull(gameOverEvent);
        assertEquals(playerId, gameOverEvent.getWinnerId());
        assertEquals(mockRankings, gameOverEvent.getRanking());

        assertFalse(gameService.isGameInProgress());
        verify(turnManagementService, never()).startNextTurn(any(), any());
    }

    @Test
    @DisplayName("Should start next turn after successful move without win")
    void movePawn_SuccessfulMove_ShouldStartNextTurn() {
        // Arrange
        startGameWithPlayers(3);
        String playerId = "player-0";
        Coordinates targetCoordinates = new Coordinates(1, 1);

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);
        turnContext.setHasPushed(true);

        Tile targetTile = mock(Tile.class);
        Tile spareTile = mock(Tile.class);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateMovePawn(any(), any(), any(), any(), any(), any()))
                .thenReturn(ValidationResult.success());
        when(gameBoardManagementService.getTileAt(any(GameBoard.class), eq(targetCoordinates)))
                .thenReturn(targetTile);
        when(playerStateManagementService.collectTreasure(playerState, targetTile))
                .thenReturn(null);
        when(playerStateManagementService.collectBonus(playerState, targetTile)).thenReturn(null);
        when(playerStateManagementService.hasWon(playerState)).thenReturn(false);

        GameBoard mockBoard = gameService.getGameBoard();
        when(mockBoard.getSpareTile()).thenReturn(spareTile);

        // Act
        gameService.movePawn(playerId, targetCoordinates);

        // Assert
        verify(turnManagementService).startNextTurn(mockPlayerStates, spareTile);
    }

    @Test
    @DisplayName("Should set.isHasMoved flag after move")
    void movePawn_AfterMove_ShouldSetHasMovedFlag() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";
        Coordinates targetCoordinates = new Coordinates(1, 1);

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);
        turnContext.setHasPushed(true);

        Tile targetTile = mock(Tile.class);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateMovePawn(any(), any(), any(), any(), any(), any()))
                .thenReturn(ValidationResult.success());
        when(gameBoardManagementService.getTileAt(any(GameBoard.class), eq(targetCoordinates)))
                .thenReturn(targetTile);
        when(playerStateManagementService.collectTreasure(playerState, targetTile))
                .thenReturn(null);
        when(playerStateManagementService.collectBonus(playerState, targetTile)).thenReturn(null);
        when(playerStateManagementService.hasWon(playerState)).thenReturn(false);

        // Act
        gameService.movePawn(playerId, targetCoordinates);

        // Assert
        assertTrue(turnContext.isHasMoved());
    }

    @Test
    @DisplayName("Should not send next treasure when no treasure collected")
    void movePawn_NoTreasureCollected_ShouldNotSendNextTreasure() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";
        Coordinates targetCoordinates = new Coordinates(1, 1);

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);
        turnContext.setHasPushed(true);

        Tile targetTile = mock(Tile.class);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateMovePawn(any(), any(), any(), any(), any(), any()))
                .thenReturn(ValidationResult.success());
        when(gameBoardManagementService.getTileAt(any(GameBoard.class), eq(targetCoordinates)))
                .thenReturn(targetTile);
        when(playerStateManagementService.collectTreasure(playerState, targetTile))
                .thenReturn(null);
        when(playerStateManagementService.collectBonus(playerState, targetTile)).thenReturn(null);
        when(playerStateManagementService.hasWon(playerState)).thenReturn(false);

        // Act
        gameService.movePawn(playerId, targetCoordinates);

        // Assert
        verify(eventMessageService, never())
                .sendEventToPlayer(eq(playerId), any(NextTreasureCardEvent.class));
    }

    // Helper methods

    private void startGameWithPlayers(int playerCount) {
        BoardSize boardSize = new BoardSize(7, 7);
        GameBoard mockBoard = mock(GameBoard.class);
        Tile mockSpareTile = mock(Tile.class);
        List<Treasure> mockTreasures = new ArrayList<>();
        List<PlayerInfo> lobbyPlayers = TestDataFactory.createPlayerList(playerCount);
        mockPlayerStates = createMockPlayerStates(playerCount);

        when(gameBoardManagementService.initializeBoard(anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(mockBoard);
        when(gameBoardManagementService.getAllTreasures(mockBoard)).thenReturn(mockTreasures);
        when(mockBoard.getSpareTile()).thenReturn(mockSpareTile);
        when(lobbyService.getAllPlayers()).thenReturn(lobbyPlayers);
        when(playerStateManagementService.initializePlayerStates(any(), any(), any()))
                .thenReturn(mockPlayerStates);

        gameService.startGame(boardSize, 10, 5, null);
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
