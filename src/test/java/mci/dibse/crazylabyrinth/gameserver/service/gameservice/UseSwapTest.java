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
 * Tests for GameService.useSwap() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GameService - Use Swap Bonus")
class UseSwapTest {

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
    @DisplayName("Should use swap bonus successfully with valid parameters")
    void useSwap_ValidParameters_ShouldSwapSuccessfully() {
        // Arrange
        startGameWithPlayers(3);
        String playerId = "player-0";
        String targetPlayerId = "player-1";

        PlayerState playerState = mockPlayerStates.get(0);
        PlayerState targetPlayerState = mockPlayerStates.get(1);
        TurnContext turnContext = new TurnContext(playerId);
        turnContext.setTurnState(TurnState.WAITING_FOR_PUSH);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUseSwap(
                        eq(playerId), eq(turnContext), eq(playerState), eq(targetPlayerState)))
                .thenReturn(ValidationResult.success());

        // Act
        gameService.useSwap(playerId, targetPlayerId);

        // Assert
        verify(playerStateManagementService).swapPositionWith(playerState, targetPlayerState);
        verify(playerStateManagementService).useBonus(playerState, BonusType.SWAP);
        assertTrue(turnContext.isHasUsedBonus());
        assertTrue(turnContext.isHasPushed()); // Bonuses replace push action
        assertEquals(TurnState.WAITING_FOR_MOVE, turnContext.getTurnState());
        verify(eventMessageService).broadcastEvent(any(GameStateUpdateEvent.class));
    }

    @Test
    @DisplayName("Should fail when game is not in progress")
    void useSwap_GameNotInProgress_ShouldSendError() {
        // Arrange
        String playerId = "player-0";
        String targetPlayerId = "player-1";

        // Act
        gameService.useSwap(playerId, targetPlayerId);

        // Assert
        ArgumentCaptor<ActionErrorEvent> errorCaptor =
                ArgumentCaptor.forClass(ActionErrorEvent.class);
        verify(eventMessageService).sendEventToPlayer(eq(playerId), errorCaptor.capture());

        ActionErrorEvent error = errorCaptor.getValue();
        assertEquals(ErrorCode.GENERAL, error.getErrorCode());
        assertTrue(error.getMessage().contains("Game not in progress"));

        verify(playerStateManagementService, never()).swapPositionWith(any(), any());
        verify(playerStateManagementService, never()).useBonus(any(), any());
    }

    @Test
    @DisplayName("Should fail when player not found")
    void useSwap_PlayerNotFound_ShouldSendError() {
        // Arrange
        startGameWithPlayers(2);
        String unknownPlayerId = "unknown-player";
        String targetPlayerId = "player-1";

        // Act
        gameService.useSwap(unknownPlayerId, targetPlayerId);

        // Assert
        ArgumentCaptor<ActionErrorEvent> errorCaptor =
                ArgumentCaptor.forClass(ActionErrorEvent.class);
        verify(eventMessageService).sendEventToPlayer(eq(unknownPlayerId), errorCaptor.capture());

        ActionErrorEvent error = errorCaptor.getValue();
        assertEquals(ErrorCode.GENERAL, error.getErrorCode());
        assertTrue(error.getMessage().contains("Player not found"));

        verify(playerStateManagementService, never()).swapPositionWith(any(), any());
    }

    @Test
    @DisplayName("Should fail when target player not found")
    void useSwap_TargetPlayerNotFound_ShouldSendError() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";
        String unknownTargetPlayerId = "unknown-player";

        PlayerState playerState = mockPlayerStates.get(0);

        // Act
        gameService.useSwap(playerId, unknownTargetPlayerId);

        // Assert
        ArgumentCaptor<ActionErrorEvent> errorCaptor =
                ArgumentCaptor.forClass(ActionErrorEvent.class);
        verify(eventMessageService)
                .sendEventToPlayer(eq(unknownTargetPlayerId), errorCaptor.capture());

        ActionErrorEvent error = errorCaptor.getValue();
        assertEquals(ErrorCode.GENERAL, error.getErrorCode());
        assertTrue(error.getMessage().contains("Player not found"));

        verify(playerStateManagementService, never()).swapPositionWith(any(), any());
    }

    @Test
    @DisplayName("Should fail when validation fails")
    void useSwap_ValidationFails_ShouldSendError() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";
        String targetPlayerId = "player-1";

        PlayerState playerState = mockPlayerStates.get(0);
        PlayerState targetPlayerState = mockPlayerStates.get(1);
        TurnContext turnContext = new TurnContext(playerId);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUseSwap(any(), any(), any(), any()))
                .thenReturn(
                        ValidationResult.failure(
                                ErrorCode.BONUS_NOT_AVAILABLE, "Swap bonus not available"));

        // Act
        gameService.useSwap(playerId, targetPlayerId);

        // Assert
        ArgumentCaptor<ActionErrorEvent> errorCaptor =
                ArgumentCaptor.forClass(ActionErrorEvent.class);
        verify(eventMessageService).sendEventToPlayer(eq(playerId), errorCaptor.capture());

        ActionErrorEvent error = errorCaptor.getValue();
        assertEquals(ErrorCode.BONUS_NOT_AVAILABLE, error.getErrorCode());
        assertEquals("Swap bonus not available", error.getMessage());

        verify(playerStateManagementService, never()).swapPositionWith(any(), any());
        verify(playerStateManagementService, never()).useBonus(any(), any());
    }

    @Test
    @DisplayName("Should fail when player doesn't have swap bonus")
    void useSwap_NoSwapBonus_ShouldFail() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";
        String targetPlayerId = "player-1";

        PlayerState playerState = mockPlayerStates.get(0);
        PlayerState targetPlayerState = mockPlayerStates.get(1);
        TurnContext turnContext = new TurnContext(playerId);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUseSwap(any(), any(), any(), any()))
                .thenReturn(
                        ValidationResult.failure(
                                ErrorCode.BONUS_NOT_AVAILABLE, "Player does not have SWAP bonus"));

        // Act
        gameService.useSwap(playerId, targetPlayerId);

        // Assert
        verify(playerStateManagementService, never()).swapPositionWith(any(), any());
        verify(playerStateManagementService, never()).useBonus(any(), any());
    }

    @Test
    @DisplayName("Should fail when trying to swap with self")
    void useSwap_SwapWithSelf_ShouldFail() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";
        String targetPlayerId = "player-0"; // Same player

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUseSwap(any(), any(), any(), any()))
                .thenReturn(
                        ValidationResult.failure(ErrorCode.GENERAL, "Cannot swap with yourself"));

        // Act
        gameService.useSwap(playerId, targetPlayerId);

        // Assert
        verify(playerStateManagementService, never()).swapPositionWith(any(), any());
    }

    @Test
    @DisplayName("Should set turn state to WAITING_FOR_MOVE after using swap")
    void useSwap_AfterUse_ShouldSetCorrectTurnState() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";
        String targetPlayerId = "player-1";

        PlayerState playerState = mockPlayerStates.get(0);
        PlayerState targetPlayerState = mockPlayerStates.get(1);
        TurnContext turnContext = new TurnContext(playerId);
        turnContext.setTurnState(TurnState.WAITING_FOR_PUSH);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUseSwap(any(), any(), any(), any()))
                .thenReturn(ValidationResult.success());

        // Act
        gameService.useSwap(playerId, targetPlayerId);

        // Assert
        assertEquals(TurnState.WAITING_FOR_MOVE, turnContext.getTurnState());
        assertTrue(turnContext.isHasPushed());
        assertTrue(turnContext.isHasUsedBonus());
    }

    @Test
    @DisplayName("Should fail when not player's turn")
    void useSwap_NotPlayerTurn_ShouldFail() {
        // Arrange
        startGameWithPlayers(3);
        String playerId = "player-1"; // Not current player
        String targetPlayerId = "player-2";

        PlayerState playerState = mockPlayerStates.get(1);
        PlayerState targetPlayerState = mockPlayerStates.get(2);
        TurnContext turnContext = new TurnContext("player-0"); // player-0 is current

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUseSwap(any(), any(), any(), any()))
                .thenReturn(ValidationResult.failure(ErrorCode.NOT_YOUR_TURN, "Not your turn"));

        // Act
        gameService.useSwap(playerId, targetPlayerId);

        // Assert
        ArgumentCaptor<ActionErrorEvent> errorCaptor =
                ArgumentCaptor.forClass(ActionErrorEvent.class);
        verify(eventMessageService).sendEventToPlayer(eq(playerId), errorCaptor.capture());

        ActionErrorEvent error = errorCaptor.getValue();
        assertEquals(ErrorCode.GENERAL, error.getErrorCode());

        verify(playerStateManagementService, never()).swapPositionWith(any(), any());
    }

    @Test
    @DisplayName("Should broadcast game state update after successful swap")
    void useSwap_Success_ShouldBroadcastUpdate() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";
        String targetPlayerId = "player-1";

        PlayerState playerState = mockPlayerStates.get(0);
        PlayerState targetPlayerState = mockPlayerStates.get(1);
        TurnContext turnContext = new TurnContext(playerId);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUseSwap(any(), any(), any(), any()))
                .thenReturn(ValidationResult.success());

        // Act
        gameService.useSwap(playerId, targetPlayerId);

        // Assert
        verify(eventMessageService, atLeastOnce()).broadcastEvent(any(GameStateUpdateEvent.class));
    }

    @Test
    @DisplayName("Should fail when swap already used in this turn")
    void useSwap_AlreadyUsedBonus_ShouldFail() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";
        String targetPlayerId = "player-1";

        PlayerState playerState = mockPlayerStates.get(0);
        PlayerState targetPlayerState = mockPlayerStates.get(1);
        TurnContext turnContext = new TurnContext(playerId);
        turnContext.setHasUsedBonus(true);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUseSwap(any(), any(), any(), any()))
                .thenReturn(
                        ValidationResult.failure(
                                ErrorCode.GENERAL, "Bonus already used this turn"));

        // Act
        gameService.useSwap(playerId, targetPlayerId);

        // Assert
        verify(playerStateManagementService, never()).swapPositionWith(any(), any());
        verify(playerStateManagementService, never()).useBonus(any(), any());
    }

    @Test
    @DisplayName("Should swap positions between two different players")
    void useSwap_BetweenDifferentPlayers_ShouldSwapPositions() {
        // Arrange
        startGameWithPlayers(4);
        String playerId = "player-0";
        String targetPlayerId = "player-2"; // Different player

        PlayerState playerState = mockPlayerStates.get(0);
        PlayerState targetPlayerState = mockPlayerStates.get(2);
        TurnContext turnContext = new TurnContext(playerId);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUseSwap(any(), any(), any(), any()))
                .thenReturn(ValidationResult.success());

        // Act
        gameService.useSwap(playerId, targetPlayerId);

        // Assert
        verify(playerStateManagementService).swapPositionWith(playerState, targetPlayerState);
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
