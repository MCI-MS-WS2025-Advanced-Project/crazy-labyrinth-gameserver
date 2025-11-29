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
 * Tests for GameService.useBeam() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GameService - Use Beam Bonus")
class UseBeamTest {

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
    @DisplayName("Should use beam bonus successfully with valid parameters")
    void useBeam_ValidParameters_ShouldUseBeamSuccessfully() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";
        Coordinates targetCoordinates = new Coordinates(5, 5);

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);
        turnContext.setTurnState(TurnState.WAITING_FOR_PUSH);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUseBeam(
                        eq(playerId),
                        eq(turnContext),
                        eq(playerState),
                        eq(targetCoordinates),
                        any(GameBoard.class)))
                .thenReturn(ValidationResult.success());

        // Act
        gameService.useBeam(playerId, targetCoordinates);

        // Assert
        verify(playerStateManagementService).moveTo(playerState, targetCoordinates);
        verify(playerStateManagementService).useBonus(playerState, BonusType.BEAM);
        assertTrue(turnContext.isHasUsedBonus());
        assertTrue(turnContext.isHasPushed()); // Bonuses replace push action
        assertEquals(TurnState.WAITING_FOR_MOVE, turnContext.getTurnState());
        verify(eventMessageService).broadcastEvent(any(GameStateUpdateEvent.class));
    }

    @Test
    @DisplayName("Should fail when game is not in progress")
    void useBeam_GameNotInProgress_ShouldSendError() {
        // Arrange
        String playerId = "player-0";
        Coordinates targetCoordinates = new Coordinates(5, 5);

        // Act
        gameService.useBeam(playerId, targetCoordinates);

        // Assert
        ArgumentCaptor<ActionErrorEvent> errorCaptor =
                ArgumentCaptor.forClass(ActionErrorEvent.class);
        verify(eventMessageService).sendEventToPlayer(eq(playerId), errorCaptor.capture());

        ActionErrorEvent error = errorCaptor.getValue();
        assertEquals(ErrorCode.GENERAL, error.getErrorCode());
        assertTrue(error.getMessage().contains("Game not in progress"));

        verify(playerStateManagementService, never()).moveTo(any(), any());
        verify(playerStateManagementService, never()).useBonus(any(), any());
    }

    @Test
    @DisplayName("Should fail when player not found")
    void useBeam_PlayerNotFound_ShouldSendError() {
        // Arrange
        startGameWithPlayers(2);
        String unknownPlayerId = "unknown-player";
        Coordinates targetCoordinates = new Coordinates(5, 5);

        // Act
        gameService.useBeam(unknownPlayerId, targetCoordinates);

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
    void useBeam_ValidationFails_ShouldSendError() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";
        Coordinates targetCoordinates = new Coordinates(5, 5);

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUseBeam(any(), any(), any(), any(), any()))
                .thenReturn(
                        ValidationResult.failure(
                                ErrorCode.BONUS_NOT_AVAILABLE, "Beam bonus not available"));

        // Act
        gameService.useBeam(playerId, targetCoordinates);

        // Assert
        ArgumentCaptor<ActionErrorEvent> errorCaptor =
                ArgumentCaptor.forClass(ActionErrorEvent.class);
        verify(eventMessageService).sendEventToPlayer(eq(playerId), errorCaptor.capture());

        ActionErrorEvent error = errorCaptor.getValue();
        assertEquals(ErrorCode.BONUS_NOT_AVAILABLE, error.getErrorCode());
        assertEquals("Beam bonus not available", error.getMessage());

        verify(playerStateManagementService, never()).moveTo(any(), any());
        verify(playerStateManagementService, never()).useBonus(any(), any());
    }

    @Test
    @DisplayName("Should fail when player doesn't have beam bonus")
    void useBeam_NoBeamBonus_ShouldFail() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";
        Coordinates targetCoordinates = new Coordinates(5, 5);

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUseBeam(any(), any(), any(), any(), any()))
                .thenReturn(
                        ValidationResult.failure(
                                ErrorCode.BONUS_NOT_AVAILABLE, "Player does not have BEAM bonus"));

        // Act
        gameService.useBeam(playerId, targetCoordinates);

        // Assert
        verify(playerStateManagementService, never()).moveTo(any(), any());
        verify(playerStateManagementService, never()).useBonus(any(), any());
    }

    @Test
    @DisplayName("Should teleport to any valid tile on board")
    void useBeam_ToValidTile_ShouldTeleport() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";
        Coordinates targetCoordinates = new Coordinates(6, 6);

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUseBeam(any(), any(), any(), any(), any()))
                .thenReturn(ValidationResult.success());

        // Act
        gameService.useBeam(playerId, targetCoordinates);

        // Assert
        verify(playerStateManagementService).moveTo(playerState, targetCoordinates);
    }

    @Test
    @DisplayName("Should set turn state to WAITING_FOR_MOVE after using beam")
    void useBeam_AfterUse_ShouldSetCorrectTurnState() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";
        Coordinates targetCoordinates = new Coordinates(5, 5);

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);
        turnContext.setTurnState(TurnState.WAITING_FOR_PUSH);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUseBeam(any(), any(), any(), any(), any()))
                .thenReturn(ValidationResult.success());

        // Act
        gameService.useBeam(playerId, targetCoordinates);

        // Assert
        assertEquals(TurnState.WAITING_FOR_MOVE, turnContext.getTurnState());
        assertTrue(turnContext.isHasPushed());
        assertTrue(turnContext.isHasUsedBonus());
    }

    @Test
    @DisplayName("Should fail when not player's turn")
    void useBeam_NotPlayerTurn_ShouldFail() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-1"; // Not current player
        Coordinates targetCoordinates = new Coordinates(5, 5);

        PlayerState playerState = mockPlayerStates.get(1);
        TurnContext turnContext = new TurnContext("player-0"); // player-0 is current

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUseBeam(any(), any(), any(), any(), any()))
                .thenReturn(ValidationResult.failure(ErrorCode.NOT_YOUR_TURN, "Not your turn"));

        // Act
        gameService.useBeam(playerId, targetCoordinates);

        // Assert
        ArgumentCaptor<ActionErrorEvent> errorCaptor =
                ArgumentCaptor.forClass(ActionErrorEvent.class);
        verify(eventMessageService).sendEventToPlayer(eq(playerId), errorCaptor.capture());

        ActionErrorEvent error = errorCaptor.getValue();
        assertEquals(ErrorCode.NOT_YOUR_TURN, error.getErrorCode());

        verify(playerStateManagementService, never()).moveTo(any(), any());
    }

    @Test
    @DisplayName("Should broadcast game state update after successful beam use")
    void useBeam_Success_ShouldBroadcastUpdate() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";
        Coordinates targetCoordinates = new Coordinates(5, 5);

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUseBeam(any(), any(), any(), any(), any()))
                .thenReturn(ValidationResult.success());

        // Act
        gameService.useBeam(playerId, targetCoordinates);

        // Assert
        verify(eventMessageService, atLeastOnce()).broadcastEvent(any(GameStateUpdateEvent.class));
    }

    @Test
    @DisplayName("Should fail when beam already used in this turn")
    void useBeam_AlreadyUsedBonus_ShouldFail() {
        // Arrange
        startGameWithPlayers(2);
        String playerId = "player-0";
        Coordinates targetCoordinates = new Coordinates(5, 5);

        PlayerState playerState = mockPlayerStates.get(0);
        TurnContext turnContext = new TurnContext(playerId);
        turnContext.setHasUsedBonus(true);

        when(turnManagementService.getCurrentTurnContext()).thenReturn(turnContext);
        when(useCaseValidationService.validateUseBeam(any(), any(), any(), any(), any()))
                .thenReturn(
                        ValidationResult.failure(
                                ErrorCode.GENERAL, "Bonus already used this turn"));

        // Act
        gameService.useBeam(playerId, targetCoordinates);

        // Assert
        verify(playerStateManagementService, never()).moveTo(any(), any());
        verify(playerStateManagementService, never()).useBonus(any(), any());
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
