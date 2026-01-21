package mci.dibse.crazylabyrinth.gameserver.application.usecase.player;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.MockRepositoryHelper;
import mci.dibse.crazylabyrinth.gameserver.TestDataBuilder;
import mci.dibse.crazylabyrinth.gameserver.application.event.GameSnapshot;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameLockService;
import mci.dibse.crazylabyrinth.gameserver.domain.event.TurnAdvancedEvent;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.TurnState;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for PlayerTurnTimedOutUseCase
 * Maps to test cases: UT-TIMEOUT-01 through UT-TIMEOUT-10
 * Requirements: S8.2.1 (Turn Timer), Turn Skip on Timeout
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PlayerTurnTimedOutUseCase Tests")
class PlayerTurnTimedOutUseCaseTest {

    @Mock
    private GameRepositoryPort gameRepository;

    @Mock
    private DomainEventPublisher domainEventPublisher;

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @Mock
    private GameLockService gameLockService;

    private PlayerTurnTimedOutUseCase playerTurnTimedOutUseCase;
    private Game game;
    private String player0Id;
    private String player1Id;

    @BeforeEach
    void setUp() {
        // Setup GameLockService to execute actions immediately (no real locking in tests)
        doAnswer(invocation -> {
            Runnable action = invocation.getArgument(0);
            action.run();
            return null;
        }).when(gameLockService).executeWithLock(any(Runnable.class));

        playerTurnTimedOutUseCase = new PlayerTurnTimedOutUseCase(
                gameRepository,
                domainEventPublisher,
                applicationEventPublisher,
                gameLockService);

        // Create game in progress with 3 players to test turn cycling
        game = TestDataBuilder.createGameInProgress(3, 0);
        player0Id = game.getPlayers().get(0).getId();
        player1Id = game.getPlayers().get(1).getId();

        MockRepositoryHelper.setupGameRepository(gameRepository, game);
    }

    @Nested
    @DisplayName("Success Cases - Turn Skip")
    class SuccessCases {

        /**
         * UT-TIMEOUT-01: Turn timeout skips to next player
         * Verifies that the turn advances to the next player when current player times out
         */
        @Test
        @DisplayName("UT-TIMEOUT-01: Timeout skips to next player")
        void testTimeoutSkipsToNextPlayer() {
            // GIVEN: Game in progress, player 0 is current
            String currentPlayerId = game.getCurrentPlayer().getId();
            assertEquals(player0Id, currentPlayerId);

            // WHEN: Current player's turn times out
            playerTurnTimedOutUseCase.execute(currentPlayerId);

            // THEN: Turn advances to next player
            String newCurrentPlayerId = game.getCurrentPlayer().getId();
            assertNotEquals(currentPlayerId, newCurrentPlayerId);
            assertEquals(player1Id, newCurrentPlayerId);
        }

        /**
         * UT-TIMEOUT-02: Game state is saved after timeout
         * Verifies that the game repository saves the updated state
         */
        @Test
        @DisplayName("UT-TIMEOUT-02: Game state is saved")
        void testGameStateIsSaved() {
            // GIVEN: Game in progress
            String currentPlayerId = game.getCurrentPlayer().getId();

            // WHEN: Turn times out
            playerTurnTimedOutUseCase.execute(currentPlayerId);

            // THEN: Game is saved to repository
            verify(gameRepository, times(1)).save(game);
        }

        /**
         * UT-TIMEOUT-03: Domain events are published
         * Verifies that TurnAdvancedEvent is published
         */
        @Test
        @DisplayName("UT-TIMEOUT-03: Domain events published")
        void testDomainEventsPublished() {
            // GIVEN: Game in progress
            String currentPlayerId = game.getCurrentPlayer().getId();

            // WHEN: Turn times out
            playerTurnTimedOutUseCase.execute(currentPlayerId);

            // THEN: Domain events are published from the game
            verify(domainEventPublisher, times(1)).publishEventsFrom(game);

            // AND: Game has TurnAdvancedEvent in its events
            assertTrue(game.getDomainEvents().stream()
                    .anyMatch(e -> e instanceof TurnAdvancedEvent));
        }

        /**
         * UT-TIMEOUT-04: GameSnapshot event is published for state update
         * Verifies that a GameSnapshot UPDATE event is published to notify clients
         */
        @Test
        @DisplayName("UT-TIMEOUT-04: GameSnapshot UPDATE event published")
        void testGameSnapshotEventPublished() {
            // GIVEN: Game in progress
            String currentPlayerId = game.getCurrentPlayer().getId();

            // WHEN: Turn times out
            playerTurnTimedOutUseCase.execute(currentPlayerId);

            // THEN: GameSnapshot UPDATE event is published
            verify(applicationEventPublisher, times(1))
                    .publish(argThat(event ->
                        event instanceof GameSnapshot &&
                        ((GameSnapshot) event).getType() == GameSnapshot.Type.UPDATE));
        }

        /**
         * UT-TIMEOUT-05: Turn state resets to WAITING_FOR_PUSH
         * Verifies that the new player's turn starts in the correct state
         */
        @Test
        @DisplayName("UT-TIMEOUT-05: Turn state resets correctly")
        void testTurnStateResets() {
            // GIVEN: Game in progress
            String currentPlayerId = game.getCurrentPlayer().getId();

            // WHEN: Turn times out
            playerTurnTimedOutUseCase.execute(currentPlayerId);

            // THEN: Turn state is WAITING_FOR_PUSH for next player
            assertEquals(TurnState.WAITING_FOR_PUSH, game.getTurnState());
        }

        /**
         * UT-TIMEOUT-06: Player remains in game after timeout
         * Verifies that the timed-out player is not removed from the game
         */
        @Test
        @DisplayName("UT-TIMEOUT-06: Player remains in game")
        void testPlayerRemainsInGame() {
            // GIVEN: Game in progress with 3 players
            String currentPlayerId = game.getCurrentPlayer().getId();
            int initialPlayerCount = game.getPlayerCount();

            // WHEN: Turn times out
            playerTurnTimedOutUseCase.execute(currentPlayerId);

            // THEN: Player count unchanged
            assertEquals(initialPlayerCount, game.getPlayerCount());

            // AND: Timed-out player is still in the game
            assertTrue(game.getPlayers().stream()
                    .anyMatch(p -> p.getId().equals(currentPlayerId)));
        }

        /**
         * UT-TIMEOUT-07: Turn cycles correctly through all players
         * Verifies that multiple timeouts advance through all players in order
         */
        @Test
        @DisplayName("UT-TIMEOUT-07: Turn cycles through all players")
        void testTurnCyclesThroughPlayers() {
            // GIVEN: Game with 3 players
            String player0 = game.getPlayers().get(0).getId();
            String player1 = game.getPlayers().get(1).getId();
            String player2 = game.getPlayers().get(2).getId();

            // WHEN: Player 0 times out
            assertEquals(player0, game.getCurrentPlayer().getId());
            playerTurnTimedOutUseCase.execute(player0);

            // THEN: Turn advances to player 1
            assertEquals(player1, game.getCurrentPlayer().getId());

            // WHEN: Player 1 times out
            playerTurnTimedOutUseCase.execute(player1);

            // THEN: Turn advances to player 2
            assertEquals(player2, game.getCurrentPlayer().getId());

            // WHEN: Player 2 times out
            playerTurnTimedOutUseCase.execute(player2);

            // THEN: Turn cycles back to player 0
            assertEquals(player0, game.getCurrentPlayer().getId());
        }
    }

    @Nested
    @DisplayName("Validation Cases")
    class ValidationCases {

        /**
         * UT-TIMEOUT-08: Timeout ignored when game not initialized
         * Verifies no action when game doesn't exist
         */
        @Test
        @DisplayName("UT-TIMEOUT-08: No action when game not initialized")
        void testNoActionWhenGameNotInitialized() {
            // GIVEN: No game exists
            MockRepositoryHelper.setupEmptyGameRepository(gameRepository);

            // WHEN: Timeout occurs
            playerTurnTimedOutUseCase.execute(player0Id);

            // THEN: No repository save occurs
            verify(gameRepository, never()).save(any());
            verify(domainEventPublisher, never()).publishEventsFrom(any());
            verify(applicationEventPublisher, never()).publish(any());
        }

        /**
         * UT-TIMEOUT-09: Timeout ignored when game in LOBBY
         * Verifies no action when game hasn't started
         */
        @Test
        @DisplayName("UT-TIMEOUT-09: No action when game in LOBBY")
        void testNoActionWhenGameInLobby() {
            // GIVEN: Game in LOBBY status
            Game lobbyGame = TestDataBuilder.createLobbyGame(2);
            MockRepositoryHelper.setupGameRepository(gameRepository, lobbyGame);

            // WHEN: Timeout occurs
            playerTurnTimedOutUseCase.execute("player0");

            // THEN: No actions taken
            verify(gameRepository, never()).save(any());
            verify(domainEventPublisher, never()).publishEventsFrom(any());
            verify(applicationEventPublisher, never()).publish(any());
        }

        /**
         * UT-TIMEOUT-10: Timeout ignored when not current player
         * Verifies only current player's timeout is processed
         */
        @Test
        @DisplayName("UT-TIMEOUT-10: No action when not current player")
        void testNoActionWhenNotCurrentPlayer() {
            // GIVEN: Game in progress, player 0 is current
            String currentPlayerId = game.getCurrentPlayer().getId();
            String otherPlayerId = game.getPlayers().stream()
                    .filter(p -> !p.getId().equals(currentPlayerId))
                    .findFirst()
                    .orElseThrow()
                    .getId();

            // WHEN: Non-current player times out
            playerTurnTimedOutUseCase.execute(otherPlayerId);

            // THEN: No actions taken (current player hasn't changed)
            verify(gameRepository, never()).save(any());
            verify(domainEventPublisher, never()).publishEventsFrom(any());
            verify(applicationEventPublisher, never()).publish(any());
            assertEquals(currentPlayerId, game.getCurrentPlayer().getId());
        }
    }

    @Nested
    @DisplayName("Edge Cases")
    class EdgeCases {

        /**
         * Verifies timeout handled gracefully with null player ID
         */
        @Test
        @DisplayName("Null player ID handled gracefully")
        void testNullPlayerIdHandledGracefully() {
            // GIVEN: Game in progress

            // WHEN/THEN: Timeout with null player ID does not throw
            assertDoesNotThrow(() -> playerTurnTimedOutUseCase.execute(null));

            // AND: No state changes occur
            verify(gameRepository, never()).save(any());
        }

        /**
         * Verifies timeout handled gracefully with empty player ID
         */
        @Test
        @DisplayName("Empty player ID handled gracefully")
        void testEmptyPlayerIdHandledGracefully() {
            // GIVEN: Game in progress

            // WHEN/THEN: Timeout with empty player ID does not throw
            assertDoesNotThrow(() -> playerTurnTimedOutUseCase.execute(""));

            // AND: No state changes occur
            verify(gameRepository, never()).save(any());
        }

        /**
         * Verifies timeout during WAITING_FOR_MOVE phase
         */
        @Test
        @DisplayName("Timeout during WAITING_FOR_MOVE phase")
        void testTimeoutDuringWaitingForMove() {
            // GIVEN: Game in progress, player has pushed but not moved
            String currentPlayerId = game.getCurrentPlayer().getId();
            game.executePush(currentPlayerId, 1, mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction.DOWN);
            assertEquals(TurnState.WAITING_FOR_MOVE, game.getTurnState());

            // WHEN: Turn times out during move phase
            playerTurnTimedOutUseCase.execute(currentPlayerId);

            // THEN: Turn is skipped and next player gets WAITING_FOR_PUSH state
            assertNotEquals(currentPlayerId, game.getCurrentPlayer().getId());
            assertEquals(TurnState.WAITING_FOR_PUSH, game.getTurnState());
        }

        /**
         * Verifies game lock service is used to prevent race conditions
         */
        @Test
        @DisplayName("Game lock service is used")
        void testGameLockServiceIsUsed() {
            // GIVEN: Game in progress
            String currentPlayerId = game.getCurrentPlayer().getId();

            // WHEN: Turn times out
            playerTurnTimedOutUseCase.execute(currentPlayerId);

            // THEN: Lock service was used to wrap the operation
            verify(gameLockService, times(1)).executeWithLock(any(Runnable.class));
        }

        /**
         * Verifies multiple rapid timeouts are handled correctly
         */
        @Test
        @DisplayName("Multiple rapid timeouts handled")
        void testMultipleRapidTimeoutsHandled() {
            // GIVEN: Game in progress with 3 players
            String player0 = game.getPlayers().get(0).getId();
            String player1 = game.getPlayers().get(1).getId();

            // WHEN: Player 0 times out
            playerTurnTimedOutUseCase.execute(player0);

            // THEN: Turn advanced to player 1
            assertEquals(player1, game.getCurrentPlayer().getId());

            // WHEN: Player 1 times out immediately
            playerTurnTimedOutUseCase.execute(player1);

            // THEN: Turn advanced to player 2
            String player2 = game.getPlayers().get(2).getId();
            assertEquals(player2, game.getCurrentPlayer().getId());

            // AND: Game repository saved twice
            verify(gameRepository, times(2)).save(game);
        }

        /**
         * Verifies that attempting to timeout a player after game finished has no effect
         */
        @Test
        @DisplayName("Timeout after game finished has no effect")
        void testTimeoutAfterGameFinishedHasNoEffect() {
            // GIVEN: Game has finished
            game.finishGameEarly();
            MockRepositoryHelper.setupGameRepository(gameRepository, game);

            // WHEN: Timeout occurs
            playerTurnTimedOutUseCase.execute(player0Id);

            // THEN: No actions taken
            verify(gameRepository, never()).save(any());
            verify(domainEventPublisher, never()).publishEventsFrom(any());
        }
    }
}
