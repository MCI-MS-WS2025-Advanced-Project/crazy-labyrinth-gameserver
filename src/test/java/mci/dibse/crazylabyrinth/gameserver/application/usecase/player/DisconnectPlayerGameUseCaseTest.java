package mci.dibse.crazylabyrinth.gameserver.application.usecase.player;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.MockRepositoryHelper;
import mci.dibse.crazylabyrinth.gameserver.TestDataBuilder;
import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerInfoChangedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.model.enums.PlayerControlStrategy;
import mci.dibse.crazylabyrinth.gameserver.application.port.ConnectionTimeoutPort;
import mci.dibse.crazylabyrinth.gameserver.application.service.AIPlayerService;
import mci.dibse.crazylabyrinth.gameserver.application.service.ApplicationLifecycleService;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameLockService;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerContextService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for DisconnectPlayerGameUseCase
 * Tests player disconnection handling during active gameplay
 * Maps to test cases: UT-DISC-01 through UT-DISC-09
 * Requirements: S7.3.1 (Player Disconnection Handling)
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("DisconnectPlayerGameUseCase Tests")
class DisconnectPlayerGameUseCaseTest {

    @Mock
    private GameRepositoryPort gameRepository;

    @Mock
    private PlayerContextService playerContextService;

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @Mock
    private ApplicationLifecycleService lifecycleService;

    @Mock
    private AIPlayerService aiPlayerService;

    @Mock
    private ConnectionTimeoutPort connectionTimeoutPort;

    @Mock
    private GameLockService gameLockService;

    private DisconnectPlayerGameUseCase disconnectPlayerGameUseCase;

    private Game game;
    private String playerId;

    @BeforeEach
    void setUp() {
        doAnswer(invocation -> {
            Runnable action = invocation.getArgument(0);
            action.run();
            return null;
        }).when(gameLockService).executeWithLock(any(Runnable.class));

        disconnectPlayerGameUseCase = new DisconnectPlayerGameUseCase(
                gameRepository,
                playerContextService,
                applicationEventPublisher,
                lifecycleService,
                aiPlayerService,
                connectionTimeoutPort,
                gameLockService
        );

        // Create game in progress
        game = TestDataBuilder.createGameInProgress(2, 0);
        playerId = game.getPlayers().get(0).getId();
    }

    @Nested
    @DisplayName("Success Cases")
    class SuccessCases {

        @Test
        @DisplayName("UT-DISC-01: Player disconnects successfully (unintentional)")
        void testPlayerDisconnectsSuccessfully() {
            // GIVEN: Game in progress, player connected
            MockRepositoryHelper.setupGameRepository(gameRepository, game);
            when(playerContextService.isConnected(playerId)).thenReturn(true);
            when(playerContextService.areAllPlayersDisconnected()).thenReturn(false);

            // WHEN: Player disconnects unintentionally (websocket lost)
            disconnectPlayerGameUseCase.execute(playerId, false);

            // THEN: Player marked disconnected, switched to AI, timeout started
            verify(playerContextService).setConnected(playerId, false);
            verify(playerContextService).setControlStrategy(playerId, PlayerControlStrategy.AI);
            verify(connectionTimeoutPort).startReconnectTimeout(playerId);
            verify(playerContextService, never()).invalidateTokenForPlayer(playerId);
        }

        @Test
        @DisplayName("UT-DISC-01b: Player disconnects intentionally (DISCONNECT command)")
        void testPlayerDisconnectsIntentionally() {
            // GIVEN: Game in progress, player connected
            MockRepositoryHelper.setupGameRepository(gameRepository, game);
            when(playerContextService.isConnected(playerId)).thenReturn(true);
            when(playerContextService.areAllPlayersDisconnected()).thenReturn(false);

            // WHEN: Player disconnects intentionally (DISCONNECT command)
            disconnectPlayerGameUseCase.execute(playerId, true);

            // THEN: Player marked disconnected, switched to AI, token invalidated immediately
            verify(playerContextService).setConnected(playerId, false);
            verify(playerContextService).setControlStrategy(playerId, PlayerControlStrategy.AI);
            verify(playerContextService).invalidateTokenForPlayer(playerId);
            verify(connectionTimeoutPort, never()).startReconnectTimeout(playerId);
        }

        @Test
        @DisplayName("UT-DISC-02: Lifecycle handler invoked on disconnect")
        void testLifecycleHandlerInvoked() {
            // GIVEN: Game in progress, player connected
            MockRepositoryHelper.setupGameRepository(gameRepository, game);
            when(playerContextService.isConnected(playerId)).thenReturn(true);
            when(playerContextService.areAllPlayersDisconnected()).thenReturn(false);

            // WHEN: Player disconnects
            disconnectPlayerGameUseCase.execute(playerId, false);

            // THEN: Lifecycle handler called
            verify(lifecycleService).handlePlayerDisconnect();
        }

        @Test
        @DisplayName("UT-DISC-03: Event published when players still connected")
        void testEventPublishedWhenPlayersStillConnected() {
            // GIVEN: Game in progress, player connected, other players remain
            MockRepositoryHelper.setupGameRepository(gameRepository, game);
            when(playerContextService.isConnected(playerId)).thenReturn(true);
            when(playerContextService.areAllPlayersDisconnected()).thenReturn(false);

            // WHEN: Player disconnects
            disconnectPlayerGameUseCase.execute(playerId, false);

            // THEN: PlayerInfoChangedEvent published
            verify(applicationEventPublisher).publish(any(PlayerInfoChangedEvent.class));
        }

        @Test
        @DisplayName("UT-DISC-04: Multiple players can disconnect")
        void testMultiplePlayersCanDisconnect() {
            // GIVEN: Game with 2 players, both connected
            MockRepositoryHelper.setupGameRepository(gameRepository, game);
            String player1Id = game.getPlayers().get(0).getId();
            String player2Id = game.getPlayers().get(1).getId();

            // First player disconnects
            when(playerContextService.isConnected(player1Id)).thenReturn(true);
            when(playerContextService.areAllPlayersDisconnected()).thenReturn(false);

            // WHEN: First player disconnects
            disconnectPlayerGameUseCase.execute(player1Id, false);

            // THEN: First player marked disconnected
            verify(playerContextService).setConnected(player1Id, false);
            verify(playerContextService).setControlStrategy(player1Id, PlayerControlStrategy.AI);

            // Second player disconnects
            when(playerContextService.isConnected(player2Id)).thenReturn(true);
            when(playerContextService.areAllPlayersDisconnected()).thenReturn(false);

            // WHEN: Second player disconnects
            disconnectPlayerGameUseCase.execute(player2Id, false);

            // THEN: Second player marked disconnected
            verify(playerContextService).setConnected(player2Id, false);
            verify(playerContextService).setControlStrategy(player2Id, PlayerControlStrategy.AI);
        }

        @Test
        @DisplayName("UT-DISC-05: AI turn executed immediately when current player disconnects (WAITING_FOR_PUSH)")
        void testAiTurnExecutedWhenCurrentPlayerDisconnectsWaitingForPush() {
            // GIVEN: Game in progress, current player is about to disconnect
            String currentPlayerId = game.getCurrentPlayer().getId();
            MockRepositoryHelper.setupGameRepository(gameRepository, game);
            when(playerContextService.isConnected(currentPlayerId)).thenReturn(true);
            when(playerContextService.areAllPlayersDisconnected()).thenReturn(false);

            // WHEN: Current player disconnects
            disconnectPlayerGameUseCase.execute(currentPlayerId, false);

            // THEN: Player marked disconnected, switched to AI, and AI full turn executed immediately
            verify(playerContextService).setConnected(currentPlayerId, false);
            verify(playerContextService).setControlStrategy(currentPlayerId, PlayerControlStrategy.AI);
            verify(aiPlayerService).executeFullTurn(game, currentPlayerId);
            verify(aiPlayerService, never()).executeMove(any(), any());
        }

        @Test
        @DisplayName("UT-DISC-06: AI move executed immediately when current player disconnects (WAITING_FOR_MOVE)")
        void testAiMoveExecutedWhenCurrentPlayerDisconnectsWaitingForMove() {
            // GIVEN: Game in progress, current player waiting for move
            String currentPlayerId = game.getCurrentPlayer().getId();
            // Simulate push already done - game is in WAITING_FOR_MOVE state
            game.executePush(currentPlayerId, 1,
                mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction.DOWN);

            MockRepositoryHelper.setupGameRepository(gameRepository, game);
            when(playerContextService.isConnected(currentPlayerId)).thenReturn(true);
            when(playerContextService.areAllPlayersDisconnected()).thenReturn(false);

            // WHEN: Current player disconnects
            disconnectPlayerGameUseCase.execute(currentPlayerId, false);

            // THEN: Player marked disconnected, switched to AI, and AI move executed immediately
            verify(playerContextService).setConnected(currentPlayerId, false);
            verify(playerContextService).setControlStrategy(currentPlayerId, PlayerControlStrategy.AI);
            verify(aiPlayerService).executeMove(game, currentPlayerId);
            verify(aiPlayerService, never()).executeFullTurn(any(), any());
        }

        @Test
        @DisplayName("UT-DISC-07: AI not executed when non-current player disconnects")
        void testAiNotExecutedWhenNonCurrentPlayerDisconnects() {
            // GIVEN: Game in progress, non-current player is about to disconnect
            String nonCurrentPlayerId = game.getPlayers().get(1).getId(); // Not current player
            MockRepositoryHelper.setupGameRepository(gameRepository, game);
            when(playerContextService.isConnected(nonCurrentPlayerId)).thenReturn(true);
            when(playerContextService.areAllPlayersDisconnected()).thenReturn(false);

            // WHEN: Non-current player disconnects
            disconnectPlayerGameUseCase.execute(nonCurrentPlayerId, false);

            // THEN: Player marked disconnected, switched to AI, but NO AI turn executed
            verify(playerContextService).setConnected(nonCurrentPlayerId, false);
            verify(playerContextService).setControlStrategy(nonCurrentPlayerId, PlayerControlStrategy.AI);
            verify(aiPlayerService, never()).executeFullTurn(any(), any());
            verify(aiPlayerService, never()).executeMove(any(), any());
        }
    }

    @Nested
    @DisplayName("Validation Cases")
    class ValidationCases {

        @Test
        @DisplayName("UT-DISC-08: No action when player already disconnected")
        void testNoActionWhenPlayerAlreadyDisconnected() {
            // GIVEN: Game in progress, player already disconnected
            MockRepositoryHelper.setupGameRepository(gameRepository, game);
            when(playerContextService.isConnected(playerId)).thenReturn(false);

            // WHEN: Disconnect called again
            disconnectPlayerGameUseCase.execute(playerId, false);

            // THEN: No state changes or events
            verify(playerContextService, never()).setConnected(any(), anyBoolean());
            verify(playerContextService, never()).setControlStrategy(any(), any());
            verify(applicationEventPublisher, never()).publish(any());
        }

        @Test
        @DisplayName("UT-DISC-09: No action when no game exists")
        void testNoActionWhenNoGameExists() {
            // GIVEN: No game
            when(gameRepository.getGame()).thenReturn(null);

            // WHEN: Player tries to disconnect
            disconnectPlayerGameUseCase.execute(playerId, false);

            // THEN: No state changes
            verify(playerContextService, never()).setConnected(any(), anyBoolean());
            verify(applicationEventPublisher, never()).publish(any());
        }

        @Test
        @DisplayName("UT-DISC-10: No action when game in LOBBY")
        void testNoActionWhenGameInLobby() {
            // GIVEN: Game in LOBBY status
            game = TestDataBuilder.createLobbyGame(2);
            MockRepositoryHelper.setupGameRepository(gameRepository, game);

            // WHEN: Player disconnects
            disconnectPlayerGameUseCase.execute(playerId, false);

            // THEN: No state changes
            verify(playerContextService, never()).setConnected(any(), anyBoolean());
            verify(applicationEventPublisher, never()).publish(any());
        }
    }

    @Nested
    @DisplayName("Edge Cases")
    class EdgeCases {

        @Test
        @DisplayName("UT-DISC-11: No event when all players disconnected")
        void testNoEventWhenAllPlayersDisconnected() {
            // GIVEN: Game in progress, last player about to disconnect
            MockRepositoryHelper.setupGameRepository(gameRepository, game);
            when(playerContextService.isConnected(playerId)).thenReturn(true);
            when(playerContextService.areAllPlayersDisconnected()).thenReturn(true);

            // WHEN: Last player disconnects
            disconnectPlayerGameUseCase.execute(playerId, false);

            // THEN: Player marked disconnected but NO event published
            verify(playerContextService).setConnected(playerId, false);
            verify(playerContextService).setControlStrategy(playerId, PlayerControlStrategy.AI);
            verify(applicationEventPublisher, never()).publish(any());
        }

        @Test
        @DisplayName("UT-DISC-12: Handles disconnect with null player ID")
        void testHandlesDisconnectWithNullPlayerId() {
            // GIVEN: Game in progress
            MockRepositoryHelper.setupGameRepository(gameRepository, game);

            // WHEN: Disconnect with null player ID
            // THEN: Should not throw (PlayerContextService will handle validation)
            disconnectPlayerGameUseCase.execute(null, false);

            // PlayerContextService handles null validation
            verify(playerContextService).isConnected(null);
        }
    }
}
