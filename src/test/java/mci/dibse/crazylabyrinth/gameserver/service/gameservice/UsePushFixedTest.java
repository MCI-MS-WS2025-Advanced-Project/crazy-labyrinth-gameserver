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
import mci.dibse.crazylabyrinth.gameserver.model.enums.BonusType;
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
 * Tests for GameService.usePushFixed() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GameService - Use Push Fixed Bonus")
class UsePushFixedTest {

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
    @DisplayName("Should use push fixed bonus successfully with valid parameters")
    void usePushFixed_ValidParameters_ShouldPushSuccessfully() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";
        int rowOrColIndex = 0; // Fixed tile position
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);
        turnContext.setTurnState(TurnState.WAITING_FOR_PUSH);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUsePushFixed(
                        eq(playerId),
                        eq(turnContext),
                        eq(playerState),
                        any(GameBoard.class),
                        eq(rowOrColIndex),
                        eq(direction),
                        eq(tileEntrances)))
                .thenReturn(ValidationResult.success());

        // Act
        gameService.usePushFixed(playerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        verify(gameBoardManagementService)
                .pushTile(
                        any(GameBoard.class),
                        eq(rowOrColIndex),
                        eq(direction),
                        eq(tileEntrances),
                        anyList(),
                        eq(playerStateManagementService));
        verify(playerStateManagementService).useBonus(playerState, BonusType.PUSH_FIXED);
        assertTrue(turnContext.isHasUsedBonus());
        assertTrue(turnContext.isHasPushed()); // Bonuses replace push action
        assertEquals(TurnState.WAITING_FOR_MOVE, turnContext.getTurnState());
        verify(eventMessageService).broadcastEvent(any(GameStateUpdateEvent.class));
    }

    @Test
    @DisplayName("Should fail when game is not in progress")
    void usePushFixed_GameNotInProgress_ShouldSendError() {
        // Arrange
        String playerId = "player-0";
        int rowOrColIndex = 0;
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        // Act
        gameService.usePushFixed(playerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        ArgumentCaptor<ActionErrorEvent> errorCaptor =
                ArgumentCaptor.forClass(ActionErrorEvent.class);
        verify(eventMessageService).sendEventToPlayer(eq(playerId), errorCaptor.capture());

        ActionErrorEvent error = errorCaptor.getValue();
        assertEquals(ErrorCode.GENERAL, error.getErrorCode());
        assertTrue(error.getMessage().contains("Game not in progress"));

        verify(gameBoardManagementService, never())
                .pushTile(any(), anyInt(), any(), any(), any(), any());
        verify(playerStateManagementService, never()).useBonus(any(), any());
    }

    @Test
    @DisplayName("Should fail when player not found")
    void usePushFixed_PlayerNotFound_ShouldSendError() {
        // Arrange
        startGameWithPlayers(2);
        String unknownPlayerId = "unknown-player";
        int rowOrColIndex = 0;
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        // Act
        gameService.usePushFixed(unknownPlayerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        ArgumentCaptor<ActionErrorEvent> errorCaptor =
                ArgumentCaptor.forClass(ActionErrorEvent.class);
        verify(eventMessageService).sendEventToPlayer(eq(unknownPlayerId), errorCaptor.capture());

        ActionErrorEvent error = errorCaptor.getValue();
        assertEquals(ErrorCode.GENERAL, error.getErrorCode());
        assertTrue(error.getMessage().contains("Player not found"));

        verify(gameBoardManagementService, never())
                .pushTile(any(), anyInt(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("Should fail when validation fails")
    void usePushFixed_ValidationFails_ShouldSendError() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";
        int rowOrColIndex = 0;
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUsePushFixed(
                        any(), any(), any(), any(), anyInt(), any(), any()))
                .thenReturn(
                        ValidationResult.failure(
                                ErrorCode.BONUS_NOT_AVAILABLE, "Push fixed bonus not available"));

        // Act
        gameService.usePushFixed(playerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        ArgumentCaptor<ActionErrorEvent> errorCaptor =
                ArgumentCaptor.forClass(ActionErrorEvent.class);
        verify(eventMessageService).sendEventToPlayer(eq(playerId), errorCaptor.capture());

        ActionErrorEvent error = errorCaptor.getValue();
        assertEquals(ErrorCode.BONUS_NOT_AVAILABLE, error.getErrorCode());
        assertEquals("Push fixed bonus not available", error.getMessage());

        verify(gameBoardManagementService, never())
                .pushTile(any(), anyInt(), any(), any(), any(), any());
        verify(playerStateManagementService, never()).useBonus(any(), any());
    }

    @Test
    @DisplayName("Should fail when player doesn't have push fixed bonus")
    void usePushFixed_NoPushFixedBonus_ShouldFail() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";
        int rowOrColIndex = 0;
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUsePushFixed(
                        any(), any(), any(), any(), anyInt(), any(), any()))
                .thenReturn(
                        ValidationResult.failure(
                                ErrorCode.BONUS_NOT_AVAILABLE,
                                "Player does not have PUSH_FIXED bonus"));

        // Act
        gameService.usePushFixed(playerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        verify(gameBoardManagementService, never())
                .pushTile(any(), anyInt(), any(), any(), any(), any());
        verify(playerStateManagementService, never()).useBonus(any(), any());
    }

    @Test
    @DisplayName("Should allow pushing fixed tiles at corners")
    void usePushFixed_FixedTilePosition_ShouldPushSuccessfully() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";
        int rowOrColIndex = 0; // Corner position (usually fixed)
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.RIGHT);

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUsePushFixed(
                        any(), any(), any(), any(), anyInt(), any(), any()))
                .thenReturn(ValidationResult.success());

        // Act
        gameService.usePushFixed(playerId, rowOrColIndex, direction, tileEntrances);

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

    @Test
    @DisplayName("Should set turn state to WAITING_FOR_MOVE after using push fixed")
    void usePushFixed_AfterUse_ShouldSetCorrectTurnState() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";
        int rowOrColIndex = 0;
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);
        turnContext.setTurnState(TurnState.WAITING_FOR_PUSH);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUsePushFixed(
                        any(), any(), any(), any(), anyInt(), any(), any()))
                .thenReturn(ValidationResult.success());

        // Act
        gameService.usePushFixed(playerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        assertEquals(TurnState.WAITING_FOR_MOVE, turnContext.getTurnState());
        assertTrue(turnContext.isHasPushed());
        assertTrue(turnContext.isHasUsedBonus());
    }

    @Test
    @DisplayName("Should fail when not player's turn")
    void usePushFixed_NotPlayerTurn_ShouldFail() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-1"; // Not current player
        int rowOrColIndex = 0;
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        PlayerState playerState = mockPlayerStates.get(1);
        TurnContext turnContext = new TurnContext("player-0"); // player-0 is current

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUsePushFixed(
                        any(), any(), any(), any(), anyInt(), any(), any()))
                .thenReturn(ValidationResult.failure(ErrorCode.NOT_YOUR_TURN, "Not your turn"));

        // Act
        gameService.usePushFixed(playerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        ArgumentCaptor<ActionErrorEvent> errorCaptor =
                ArgumentCaptor.forClass(ActionErrorEvent.class);
        verify(eventMessageService).sendEventToPlayer(eq(playerId), errorCaptor.capture());

        ActionErrorEvent error = errorCaptor.getValue();
        assertEquals(ErrorCode.NOT_YOUR_TURN, error.getErrorCode());

        verify(gameBoardManagementService, never())
                .pushTile(any(), anyInt(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("Should broadcast game state update after successful push fixed")
    void usePushFixed_Success_ShouldBroadcastUpdate() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";
        int rowOrColIndex = 0;
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUsePushFixed(
                        any(), any(), any(), any(), anyInt(), any(), any()))
                .thenReturn(ValidationResult.success());

        // Act
        gameService.usePushFixed(playerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        verify(eventMessageService, atLeastOnce()).broadcastEvent(any(GameStateUpdateEvent.class));
    }

    @Test
    @DisplayName("Should fail when bonus already used in this turn")
    void usePushFixed_AlreadyUsedBonus_ShouldFail() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";
        int rowOrColIndex = 0;
        Direction direction = Direction.DOWN;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);
        turnContext.setHasUsedBonus(true);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUsePushFixed(
                        any(), any(), any(), any(), anyInt(), any(), any()))
                .thenReturn(
                        ValidationResult.failure(
                                ErrorCode.GENERAL, "Bonus already used this turn"));

        // Act
        gameService.usePushFixed(playerId, rowOrColIndex, direction, tileEntrances);

        // Assert
        verify(gameBoardManagementService, never())
                .pushTile(any(), anyInt(), any(), any(), any(), any());
        verify(playerStateManagementService, never()).useBonus(any(), any());
    }

    @Test
    @DisplayName("Should handle different push directions for fixed tiles")
    void usePushFixed_DifferentDirections_ShouldHandleCorrectly() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";
        int rowOrColIndex = 0;
        List<Direction> tileEntrances = Arrays.asList(Direction.UP, Direction.DOWN);

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUsePushFixed(
                        any(), any(), any(), any(), anyInt(), any(), any()))
                .thenReturn(ValidationResult.success());

        // Test each direction
        for (Direction direction :
                Arrays.asList(Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT)) {
            reset(gameBoardManagementService);

            // Act
            gameService.usePushFixed(playerId, rowOrColIndex, direction, tileEntrances);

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
}
