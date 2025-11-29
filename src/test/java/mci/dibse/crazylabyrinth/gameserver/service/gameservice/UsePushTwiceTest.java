package mci.dibse.crazylabyrinth.gameserver.service.gameservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event.ActionErrorEvent;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event.GameStateUpdateEvent;
import mci.dibse.crazylabyrinth.gameserver.model.*;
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
 * Tests for GameService.usePushTwice() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GameService - Use Push Twice Bonus")
class UsePushTwiceTest {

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
    @DisplayName("Should use push twice bonus successfully with valid parameters")
    void usePushTwice_ValidParameters_ShouldActivateSuccessfully() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);
        turnContext.setTurnState(TurnState.WAITING_FOR_PUSH);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUsePushTwice(
                        eq(playerId), eq(turnContext), eq(playerState)))
                .thenReturn(ValidationResult.success());

        // Act
        gameService.usePushTwice(playerId);

        // Assert
        verify(playerStateManagementService).useBonus(playerState, BonusType.PUSH_TWICE);
        assertTrue(turnContext.isCanPushTwice());
        assertTrue(turnContext.isHasUsedBonus());
        verify(eventMessageService).broadcastEvent(any(GameStateUpdateEvent.class));
    }

    @Test
    @DisplayName("Should fail when game is not in progress")
    void usePushTwice_GameNotInProgress_ShouldSendError() {
        // Arrange
        String playerId = "player-0";

        // Act
        gameService.usePushTwice(playerId);

        // Assert
        ArgumentCaptor<ActionErrorEvent> errorCaptor =
                ArgumentCaptor.forClass(ActionErrorEvent.class);
        verify(eventMessageService).sendEventToPlayer(eq(playerId), errorCaptor.capture());

        ActionErrorEvent error = errorCaptor.getValue();
        assertEquals(ErrorCode.GENERAL, error.getErrorCode());
        assertTrue(error.getMessage().contains("Game not in progress"));

        verify(playerStateManagementService, never()).useBonus(any(), any());
    }

    @Test
    @DisplayName("Should fail when player not found")
    void usePushTwice_PlayerNotFound_ShouldSendError() {
        // Arrange
        startGameWithPlayers(2);
        String unknownPlayerId = "unknown-player";

        // Act
        gameService.usePushTwice(unknownPlayerId);

        // Assert
        ArgumentCaptor<ActionErrorEvent> errorCaptor =
                ArgumentCaptor.forClass(ActionErrorEvent.class);
        verify(eventMessageService).sendEventToPlayer(eq(unknownPlayerId), errorCaptor.capture());

        ActionErrorEvent error = errorCaptor.getValue();
        assertEquals(ErrorCode.GENERAL, error.getErrorCode());
        assertTrue(error.getMessage().contains("Player not found"));

        verify(playerStateManagementService, never()).useBonus(any(), any());
    }

    @Test
    @DisplayName("Should fail when validation fails")
    void usePushTwice_ValidationFails_ShouldSendError() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUsePushTwice(any(), any(), any()))
                .thenReturn(
                        ValidationResult.failure(
                                ErrorCode.BONUS_NOT_AVAILABLE, "Push twice bonus not available"));

        // Act
        gameService.usePushTwice(playerId);

        // Assert
        ArgumentCaptor<ActionErrorEvent> errorCaptor =
                ArgumentCaptor.forClass(ActionErrorEvent.class);
        verify(eventMessageService).sendEventToPlayer(eq(playerId), errorCaptor.capture());

        ActionErrorEvent error = errorCaptor.getValue();
        assertEquals(ErrorCode.BONUS_NOT_AVAILABLE, error.getErrorCode());
        assertEquals("Push twice bonus not available", error.getMessage());

        verify(playerStateManagementService, never()).useBonus(any(), any());
    }

    @Test
    @DisplayName("Should fail when player doesn't have push twice bonus")
    void usePushTwice_NoPushTwiceBonus_ShouldFail() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUsePushTwice(any(), any(), any()))
                .thenReturn(
                        ValidationResult.failure(
                                ErrorCode.BONUS_NOT_AVAILABLE,
                                "Player does not have PUSH_TWICE bonus"));

        // Act
        gameService.usePushTwice(playerId);

        // Assert
        verify(playerStateManagementService, never()).useBonus(any(), any());
    }

    @Test
    @DisplayName("Should set canPushTwice flag after activation")
    void usePushTwice_AfterActivation_ShouldSetCanPushTwiceFlag() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);
        turnContext.setTurnState(TurnState.WAITING_FOR_PUSH);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUsePushTwice(any(), any(), any()))
                .thenReturn(ValidationResult.success());

        // Act
        gameService.usePushTwice(playerId);

        // Assert
        assertTrue(turnContext.isCanPushTwice());
        assertTrue(turnContext.isHasUsedBonus());
    }

    @Test
    @DisplayName("Should fail when not player's turn")
    void usePushTwice_NotPlayerTurn_ShouldFail() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-1"; // Not current player

        PlayerState playerState = mockPlayerStates.get(1);
        TurnContext turnContext = new TurnContext("player-0"); // player-0 is current

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUsePushTwice(any(), any(), any()))
                .thenReturn(ValidationResult.failure(ErrorCode.NOT_YOUR_TURN, "Not your turn"));

        // Act
        gameService.usePushTwice(playerId);

        // Assert
        ArgumentCaptor<ActionErrorEvent> errorCaptor =
                ArgumentCaptor.forClass(ActionErrorEvent.class);
        verify(eventMessageService).sendEventToPlayer(eq(playerId), errorCaptor.capture());

        ActionErrorEvent error = errorCaptor.getValue();
        assertEquals(ErrorCode.NOT_YOUR_TURN, error.getErrorCode());

        verify(playerStateManagementService, never()).useBonus(any(), any());
    }

    @Test
    @DisplayName("Should broadcast game state update after successful activation")
    void usePushTwice_Success_ShouldBroadcastUpdate() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUsePushTwice(any(), any(), any()))
                .thenReturn(ValidationResult.success());

        // Act
        gameService.usePushTwice(playerId);

        // Assert
        verify(eventMessageService, atLeastOnce()).broadcastEvent(any(GameStateUpdateEvent.class));
    }

    @Test
    @DisplayName("Should fail when bonus already used in this turn")
    void usePushTwice_AlreadyUsedBonus_ShouldFail() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);
        turnContext.setHasUsedBonus(true);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUsePushTwice(any(), any(), any()))
                .thenReturn(
                        ValidationResult.failure(
                                ErrorCode.GENERAL, "Bonus already used this turn"));

        // Act
        gameService.usePushTwice(playerId);

        // Assert
        verify(playerStateManagementService, never()).useBonus(any(), any());
    }

    @Test
    @DisplayName("Should not change turn state when activating push twice")
    void usePushTwice_AfterActivation_ShouldNotChangeTurnState() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);
        turnContext.setTurnState(TurnState.WAITING_FOR_PUSH);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUsePushTwice(any(), any(), any()))
                .thenReturn(ValidationResult.success());

        // Act
        gameService.usePushTwice(playerId);

        // Assert
        // Turn state should remain WAITING_FOR_PUSH as player still needs to push
        assertEquals(TurnState.WAITING_FOR_PUSH, turnContext.getTurnState());
    }

    @Test
    @DisplayName("Should fail when already pushed in this turn")
    void usePushTwice_AlreadyPushed_ShouldFail() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);
        turnContext.setHasPushed(true);
        turnContext.setTurnState(TurnState.WAITING_FOR_MOVE);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUsePushTwice(any(), any(), any()))
                .thenReturn(
                        ValidationResult.failure(
                                ErrorCode.GENERAL,
                                "Cannot activate push twice after already pushing"));

        // Act
        gameService.usePushTwice(playerId);

        // Assert
        verify(playerStateManagementService, never()).useBonus(any(), any());
    }

    @Test
    @DisplayName("Should remove bonus from player inventory after use")
    void usePushTwice_AfterUse_ShouldRemoveBonusFromInventory() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUsePushTwice(any(), any(), any()))
                .thenReturn(ValidationResult.success());

        // Act
        gameService.usePushTwice(playerId);

        // Assert
        verify(playerStateManagementService).useBonus(playerState, BonusType.PUSH_TWICE);
    }

    @Test
    @DisplayName("Should allow player to push twice after activation")
    void usePushTwice_AfterActivation_ShouldAllowTwoPushes() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUsePushTwice(any(), any(), any()))
                .thenReturn(ValidationResult.success());

        // Act
        gameService.usePushTwice(playerId);

        // Assert
        assertTrue(turnContext.isCanPushTwice());
        // The canPushTwice flag should be checked by validation logic to allow two pushes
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
