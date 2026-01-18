package mci.dibse.crazylabyrinth.gameserver.application.usecase.lobby;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.TestDataBuilder;
import mci.dibse.crazylabyrinth.gameserver.application.event.LobbyStateChangedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.service.ApplicationLifecycleService;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameLockService;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerContextService;
import mci.dibse.crazylabyrinth.gameserver.domain.factory.GameFactory;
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
 * Unit tests for ReturnToLobbyUseCase
 * Tests returning players to lobby after game ends
 * Maps to test cases: UT-RETURN-01 through UT-RETURN-07
 * Requirements: S6.3.1 (Return to Lobby)
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ReturnToLobbyUseCase Tests")
class ReturnToLobbyUseCaseTest {

    @Mock
    private GameRepositoryPort gameRepository;

    @Mock
    private GameFactory gameFactory;

    @Mock
    private PlayerContextService playerContextService;

    @Mock
    private ApplicationLifecycleService lifecycleService;

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @Mock
    private GameLockService gameLockService;

    private ReturnToLobbyUseCase returnToLobbyUseCase;

    private Game finishedGame;
    private Game newLobby;

    @BeforeEach
    void setUp() {
        doAnswer(invocation -> {
            Runnable action = invocation.getArgument(0);
            action.run();
            return null;
        }).when(gameLockService).executeWithLock(any(Runnable.class));

        returnToLobbyUseCase = new ReturnToLobbyUseCase(
                gameRepository,
                gameFactory,
                playerContextService,
                lifecycleService,
                applicationEventPublisher,
                gameLockService
        );

        finishedGame = TestDataBuilder.createGameInProgress(2, 0);
        newLobby = TestDataBuilder.createLobbyGame(0);
        when(gameFactory.createLobby()).thenReturn(newLobby);
    }

    @Nested
    @DisplayName("Success Cases")
    class SuccessCases {

        @Test
        @DisplayName("UT-RETURN-01: Lifecycle prepared for lobby return")
        void testLifecyclePreparedForLobbyReturn() {
            // GIVEN: Finished game, all players connected
            for (var player : finishedGame.getPlayers()) {
                when(playerContextService.isConnected(player.getId())).thenReturn(true);
            }

            // WHEN: Return to lobby
            returnToLobbyUseCase.execute(finishedGame);

            // THEN: Lifecycle service called
            verify(lifecycleService).prepareForLobbyReturn(finishedGame);
        }

        @Test
        @DisplayName("UT-RETURN-02: New lobby created with connected players")
        void testNewLobbyCreatedWithConnectedPlayers() {
            // GIVEN: Finished game, all players connected
            for (var player : finishedGame.getPlayers()) {
                when(playerContextService.isConnected(player.getId())).thenReturn(true);
            }

            // WHEN: Return to lobby
            returnToLobbyUseCase.execute(finishedGame);

            // THEN: New lobby created
            verify(gameFactory).createLobby();
        }

        @Test
        @DisplayName("UT-RETURN-03: New lobby saved to repository")
        void testNewLobbySavedToRepository() {
            // GIVEN: Finished game, all players connected
            for (var player : finishedGame.getPlayers()) {
                when(playerContextService.isConnected(player.getId())).thenReturn(true);
            }

            // WHEN: Return to lobby
            returnToLobbyUseCase.execute(finishedGame);

            // THEN: Game saved
            verify(gameRepository).save(any(Game.class));
        }

        @Test
        @DisplayName("UT-RETURN-04: Lobby state event published")
        void testLobbyStateEventPublished() {
            // GIVEN: Finished game, all players connected
            for (var player : finishedGame.getPlayers()) {
                when(playerContextService.isConnected(player.getId())).thenReturn(true);
            }

            // WHEN: Return to lobby
            returnToLobbyUseCase.execute(finishedGame);

            // THEN: LobbyStateChanged event published
            verify(applicationEventPublisher).publish(any(LobbyStateChangedEvent.class));
        }

        @Test
        @DisplayName("UT-RETURN-05: Only connected players in new lobby")
        void testOnlyConnectedPlayersInNewLobby() {
            // GIVEN: Finished game, 1 connected, 1 disconnected
            String player1Id = finishedGame.getPlayers().get(0).getId();
            String player2Id = finishedGame.getPlayers().get(1).getId();
            when(playerContextService.isConnected(player1Id)).thenReturn(true);
            when(playerContextService.isConnected(player2Id)).thenReturn(false);

            // WHEN: Return to lobby
            returnToLobbyUseCase.execute(finishedGame);

            // THEN: Connection status checked for both players
            verify(playerContextService).isConnected(player1Id);
            verify(playerContextService).isConnected(player2Id);
        }

        @Test
        @DisplayName("UT-RETURN-06: Works with all players disconnected")
        void testWorksWithAllPlayersDisconnected() {
            // GIVEN: Finished game, all players disconnected
            for (var player : finishedGame.getPlayers()) {
                when(playerContextService.isConnected(player.getId())).thenReturn(false);
            }

            // WHEN: Return to lobby
            returnToLobbyUseCase.execute(finishedGame);

            // THEN: Empty lobby created
            verify(gameFactory).createLobby();
            verify(gameRepository).save(any(Game.class));
        }

        @Test
        @DisplayName("UT-RETURN-07: Works with game of any player count")
        void testWorksWithGameOfAnyPlayerCount() {
            // GIVEN: Finished game with 4 players
            finishedGame = TestDataBuilder.createGameInProgress(4, 0);
            for (var player : finishedGame.getPlayers()) {
                when(playerContextService.isConnected(player.getId())).thenReturn(true);
            }

            // WHEN: Return to lobby
            returnToLobbyUseCase.execute(finishedGame);

            // THEN: All player connections checked
            for (var player : finishedGame.getPlayers()) {
                verify(playerContextService).isConnected(player.getId());
            }
        }
    }
}
