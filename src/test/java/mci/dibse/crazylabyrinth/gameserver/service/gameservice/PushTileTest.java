package mci.dibse.crazylabyrinth.gameserver.service.gameservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event.ActionErrorEvent;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event.GameStateUpdateEvent;
import mci.dibse.crazylabyrinth.gameserver.model.*;
import mci.dibse.crazylabyrinth.gameserver.model.ValidationResult;
import mci.dibse.crazylabyrinth.gameserver.model.enums.Direction;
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
 * Tests for GameService.pushTile() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GameService - Push Tile")
class PushTileTest {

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
    @DisplayName("Should push tile successfully with valid parameters")
    void pushTile_ValidParameters_ShouldPushSuccessfully() {
        // Arrange
        startGameWithPlayers(2);

        String playerId = "player-0";
        int rowOrColIndex = 1;
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        TurnContext turnContext = new TurnContext(playerId);
        PushActionInfo lastPush = null;

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validatePushTile(
                        eq(playerId),
                        eq(turnContext),
                        eq(lastPush),
                        any(GameBoard.class),
                        eq(rowOrColIndex),
                        eq(direction),
                        eq(tileEntrances)))
                .thenReturn(ValidationResult.success());

        GameBoard mockBoard = gameService.getGameBoard();
        when(mockBoard.getLastPush()).thenReturn(lastPush);

        // Act
        gameService.pushTile(playerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        verify(gameBoardManagementService)
                .pushTile(
                        any(GameBoard.class),
                        eq(rowOrColIndex),
                        eq(direction),
                        eq(tileEntrances),
                        anyList(),
                        eq(playerStateManagementService));
        verify(eventMessageService).broadcastEvent(any(GameStateUpdateEvent.class));

        assertTrue(turnContext.isHasPushed());
        assertEquals(1, turnContext.getPushCount());
        assertEquals(TurnState.WAITING_FOR_MOVE, turnContext.getTurnState());
    }

    @Test
    @DisplayName("Should fail when game is not in progress")
    void pushTile_GameNotInProgress_ShouldSendError() {
        // Arrange
        String playerId = "player-0";
        int rowOrColIndex = 1;
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        // Act
        gameService.pushTile(playerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        ArgumentCaptor<ActionErrorEvent> errorCaptor =
                ArgumentCaptor.forClass(ActionErrorEvent.class);
        verify(eventMessageService).sendEventToPlayer(eq(playerId), errorCaptor.capture());

        ActionErrorEvent error = errorCaptor.getValue();
        assertEquals(ErrorCode.GENERAL, error.getErrorCode());
        assertTrue(error.getMessage().contains("Game not in progress"));

        verify(gameBoardManagementService, never())
                .pushTile(any(), anyInt(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("Should fail when validation fails")
    void pushTile_ValidationFails_ShouldSendError() {
        // Arrange
        startGameWithPlayers(2);

        String playerId = "player-0";
        int rowOrColIndex = 1;
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        TurnContext turnContext = new TurnContext(playerId);
        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validatePushTile(
                        any(), any(), any(), any(), anyInt(), any(), any()))
                .thenReturn(ValidationResult.failure(ErrorCode.NOT_YOUR_TURN, "Not your turn"));

        GameBoard mockBoard = gameService.getGameBoard();
        when(mockBoard.getLastPush()).thenReturn(null);

        // Act
        gameService.pushTile(playerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        ArgumentCaptor<ActionErrorEvent> errorCaptor =
                ArgumentCaptor.forClass(ActionErrorEvent.class);
        verify(eventMessageService).sendEventToPlayer(eq(playerId), errorCaptor.capture());

        ActionErrorEvent error = errorCaptor.getValue();
        assertEquals(ErrorCode.NOT_YOUR_TURN, error.getErrorCode());
        assertEquals("Not your turn", error.getMessage());

        verify(gameBoardManagementService, never())
                .pushTile(any(), anyInt(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("Should prevent pushing same row/col back immediately")
    void pushTile_ReverseLastPush_ShouldFail() {
        // Arrange
        startGameWithPlayers(2);

        String playerId = "player-0";
        int rowOrColIndex = 1;
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        TurnContext turnContext = new TurnContext(playerId);
        PushActionInfo lastPush = new PushActionInfo(rowOrColIndex, Direction.UP);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validatePushTile(
                        any(), any(), any(), any(), anyInt(), any(), any()))
                .thenReturn(
                        ValidationResult.failure(
                                ErrorCode.INVALID_PUSH, "Cannot reverse last push"));

        GameBoard mockBoard = gameService.getGameBoard();
        when(mockBoard.getLastPush()).thenReturn(lastPush);

        // Act
        gameService.pushTile(playerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        ArgumentCaptor<ActionErrorEvent> errorCaptor =
                ArgumentCaptor.forClass(ActionErrorEvent.class);
        verify(eventMessageService).sendEventToPlayer(eq(playerId), errorCaptor.capture());

        ActionErrorEvent error = errorCaptor.getValue();
        assertEquals(ErrorCode.INVALID_PUSH, error.getErrorCode());

        verify(gameBoardManagementService, never())
                .pushTile(any(), anyInt(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("Should increment push count correctly")
    void pushTile_MultiplePushes_ShouldIncrementCount() {
        // Arrange
        startGameWithPlayers(2);

        String playerId = "player-0";
        int rowOrColIndex = 1;
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        TurnContext turnContext = new TurnContext(playerId);
        turnContext.setCanPushTwice(true);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validatePushTile(
                        any(), any(), any(), any(), anyInt(), any(), any()))
                .thenReturn(ValidationResult.success());

        GameBoard mockBoard = gameService.getGameBoard();
        when(mockBoard.getLastPush()).thenReturn(null);

        // Act - First push
        gameService.pushTile(playerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        assertEquals(1, turnContext.getPushCount());
        assertTrue(turnContext.isHasPushed());
    }

    @Test
    @DisplayName("Should update turn state to WAITING_FOR_MOVE after push")
    void pushTile_AfterPush_ShouldUpdateTurnState() {
        // Arrange
        startGameWithPlayers(2);

        String playerId = "player-0";
        int rowOrColIndex = 1;
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        TurnContext turnContext = new TurnContext(playerId);
        turnContext.setTurnState(TurnState.WAITING_FOR_PUSH);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validatePushTile(
                        any(), any(), any(), any(), anyInt(), any(), any()))
                .thenReturn(ValidationResult.success());

        GameBoard mockBoard = gameService.getGameBoard();
        when(mockBoard.getLastPush()).thenReturn(null);

        // Act
        gameService.pushTile(playerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        assertEquals(TurnState.WAITING_FOR_MOVE, turnContext.getTurnState());
    }

    @Test
    @DisplayName("Should broadcast game state update after successful push")
    void pushTile_Success_ShouldBroadcastUpdate() {
        // Arrange
        startGameWithPlayers(2);

        String playerId = "player-0";
        int rowOrColIndex = 1;
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        TurnContext turnContext = new TurnContext(playerId);
        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validatePushTile(
                        any(), any(), any(), any(), anyInt(), any(), any()))
                .thenReturn(ValidationResult.success());

        GameBoard mockBoard = gameService.getGameBoard();
        when(mockBoard.getLastPush()).thenReturn(null);

        // Act
        gameService.pushTile(playerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        ArgumentCaptor<GameStateUpdateEvent> eventCaptor =
                ArgumentCaptor.forClass(GameStateUpdateEvent.class);
        verify(eventMessageService, atLeastOnce()).broadcastEvent(eventCaptor.capture());

        boolean hasGameStateUpdate =
                eventCaptor.getAllValues().stream()
                        .anyMatch(event -> event instanceof GameStateUpdateEvent);
        assertTrue(hasGameStateUpdate);
    }

    @Test
    @DisplayName("Should handle different push directions correctly")
    void pushTile_DifferentDirections_ShouldHandleCorrectly() {
        // Arrange
        startGameWithPlayers(2);

        String playerId = "player-0";
        int rowOrColIndex = 1;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        TurnContext turnContext = new TurnContext(playerId);
        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validatePushTile(
                        any(), any(), any(), any(), anyInt(), any(), any()))
                .thenReturn(ValidationResult.success());

        GameBoard mockBoard = gameService.getGameBoard();
        when(mockBoard.getLastPush()).thenReturn(null);

        // Test each direction
        for (Direction direction :
                Arrays.asList(Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT)) {
            reset(gameBoardManagementService);

            // Act
            gameService.pushTile(playerId, rowOrColIndex, direction, tileEntrances);

            // Assert
            verify(gameBoardManagementService)
                    .pushTile(
                            any(GameBoard.class),
                            eq(rowOrColIndex),
                            eq(direction),
                            eq(tileEntrances),
                            anyList(),
                            eq(playerStateManagementService));
        }
    }

    @Test
    @DisplayName("Should handle different tile entrance configurations")
    void pushTile_DifferentTileEntrances_ShouldHandleCorrectly() {
        // Arrange
        startGameWithPlayers(2);

        String playerId = "player-0";
        int rowOrColIndex = 1;
        Direction direction = Direction.DOWN;

        TurnContext turnContext = new TurnContext(playerId);
        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validatePushTile(
                        any(), any(), any(), any(), anyInt(), any(), any()))
                .thenReturn(ValidationResult.success());

        GameBoard mockBoard = gameService.getGameBoard();
        when(mockBoard.getLastPush()).thenReturn(null);

        List<List<Direction>> entranceConfigs =
                Arrays.asList(
                        Arrays.asList(Direction.UP, Direction.DOWN), // Straight
                        Arrays.asList(Direction.UP, Direction.RIGHT), // Corner
                        Arrays.asList(Direction.UP, Direction.RIGHT, Direction.DOWN) // T-junction
                        );

        for (List<Direction> entrances : entranceConfigs) {
            reset(gameBoardManagementService);

            // Act
            gameService.pushTile(playerId, rowOrColIndex, direction, entrances);

            // Assert
            verify(gameBoardManagementService)
                    .pushTile(
                            any(GameBoard.class),
                            eq(rowOrColIndex),
                            eq(direction),
                            eq(entrances),
                            anyList(),
                            eq(playerStateManagementService));
        }
    }

    // Helper methods

    private void startGameWithPlayers(int playerCount) {
        BoardSize boardSize = new BoardSize(7, 7);
        GameBoard mockBoard = mock(GameBoard.class);
        Tile mockSpareTile = mock(Tile.class);
        List<Treasure> mockTreasures = new ArrayList<>();
        List<PlayerInfo> lobbyPlayers = TestDataFactory.createPlayerList(playerCount);
        List<PlayerState> mockPlayerStates = createMockPlayerStates(playerCount);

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
}
