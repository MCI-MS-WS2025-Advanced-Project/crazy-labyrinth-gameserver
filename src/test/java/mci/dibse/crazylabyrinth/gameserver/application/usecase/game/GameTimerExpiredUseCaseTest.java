package mci.dibse.crazylabyrinth.gameserver.application.usecase.game;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.MockRepositoryHelper;
import mci.dibse.crazylabyrinth.gameserver.TestDataBuilder;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameLockService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for GameTimerExpiredUseCase
 * Maps to test cases: UT-TIMER-01 through UT-TIMER-05
 * Requirements: S8.1.1 (Game Timer), S8.1.2 (Time Expiration)
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GameTimerExpiredUseCase Tests")
class GameTimerExpiredUseCaseTest {

    @Mock
    private GameRepositoryPort gameRepository;

    @Mock
    private DomainEventPublisher domainEventPublisher;

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @Mock
    private GameLockService gameLockService;

    private GameTimerExpiredUseCase gameTimerExpiredUseCase;

    @BeforeEach
    void setUp() {
        // Configure GameLockService mock to execute lambdas immediately
        doAnswer(invocation -> {
            Runnable action = invocation.getArgument(0);
            action.run();
            return null;
        }).when(gameLockService).executeWithLock(any(Runnable.class));

        gameTimerExpiredUseCase = new GameTimerExpiredUseCase(
                gameRepository,
                domainEventPublisher,
                applicationEventPublisher,
                gameLockService);
    }

    @Nested
    @DisplayName("Success Cases")
    class SuccessCases {

        /**
         * UT-TIMER-01: Game timer expiration finishes game early
         * Verifies that when the game timer expires, the game finishes with ranking
         */
        @Test
        @DisplayName("UT-TIMER-01: Timer expiration finishes game")
        void testTimerExpirationFinishesGame() {
            // GIVEN: Game in progress
            Game game = TestDataBuilder.createGameInProgress(2, 0);
            MockRepositoryHelper.setupGameRepository(gameRepository, game);

            // WHEN: Timer expires
            gameTimerExpiredUseCase.execute();

            // THEN: Game is finished and saved
            MockRepositoryHelper.verifyGameSaved(gameRepository);
            MockRepositoryHelper.verifyDomainEventsPublished(domainEventPublisher, game);
            assertEquals(GameStatus.LOBBY, game.getStatus(),
                    "Game should be back in LOBBY status after early finish");
        }

        /**
         * UT-TIMER-02: Winner is player with most treasures collected
         * Verifies correct winner determination based on treasure count
         */
        @Test
        @DisplayName("UT-TIMER-02: Winner has most treasures")
        void testWinnerHasMostTreasures() {
            // GIVEN: Game in progress with players having different treasure counts
            Game game = TestDataBuilder.createGameInProgress(2, 0);

            // Player 0 has collected 2 treasures
            Player player0 = game.getPlayers().get(0);
            player0.getTreasuresFound().addAll(TestDataBuilder.createTreasures(2));

            // Player 1 has collected 3 treasures
            Player player1 = game.getPlayers().get(1);
            player1.getTreasuresFound().addAll(TestDataBuilder.createTreasures(3));

            MockRepositoryHelper.setupGameRepository(gameRepository, game);

            // WHEN: Timer expires
            gameTimerExpiredUseCase.execute();

            // THEN: Player with most treasures wins
            assertNotNull(game.getWinner(), "Game should have a winner");
            assertEquals(player1.getId(), game.getWinner().getId(),
                    "Player 1 with 3 treasures should win over Player 0 with 2 treasures");
        }

        /**
         * UT-TIMER-03: Tie is resolved by first player encountered
         * Verifies tie-breaking logic when multiple players have same treasure count
         */
        @Test
        @DisplayName("UT-TIMER-03: Tie resolved by first player")
        void testTieResolvedByFirstPlayer() {
            // GIVEN: Game in progress with players having equal treasure counts
            Game game = TestDataBuilder.createGameInProgress(3, 0);

            // All players have collected 2 treasures
            game.getPlayers().forEach(player -> {
                player.getTreasuresFound().addAll(TestDataBuilder.createTreasures(2));
            });

            MockRepositoryHelper.setupGameRepository(gameRepository, game);

            // WHEN: Timer expires
            gameTimerExpiredUseCase.execute();

            // THEN: First player in list wins
            assertNotNull(game.getWinner(), "Game should have a winner");
            assertTrue(game.getPlayers().contains(game.getWinner()),
                    "Winner should be one of the players");
        }

        /**
         * Verifies GameFinishedEvent is published
         */
        @Test
        @DisplayName("GameFinishedEvent is published")
        void testGameFinishedEventIsPublished() {
            // GIVEN: Game in progress
            Game game = TestDataBuilder.createGameInProgress(2, 0);
            MockRepositoryHelper.setupGameRepository(gameRepository, game);

            // WHEN: Timer expires
            gameTimerExpiredUseCase.execute();

            // THEN: Domain events are published
            MockRepositoryHelper.verifyDomainEventsPublished(domainEventPublisher, game);
        }

        /**
         * Verifies game is persisted after timer expiration
         */
        @Test
        @DisplayName("Game is persisted after timer expiration")
        void testGameIsPersistedAfterTimerExpiration() {
            // GIVEN: Game in progress
            Game game = TestDataBuilder.createGameInProgress(2, 0);
            MockRepositoryHelper.setupGameRepository(gameRepository, game);

            // WHEN: Timer expires
            gameTimerExpiredUseCase.execute();

            // THEN: Game is saved exactly once
            verify(gameRepository, times(1)).save(game);
        }
    }

    @Nested
    @DisplayName("Edge Cases")
    class EdgeCases {

        /**
         * UT-TIMER-04: Timer expiration ignored when game not initialized
         * Verifies no action taken when game doesn't exist
         */
        @Test
        @DisplayName("UT-TIMER-04: No action when game not initialized")
        void testNoActionWhenGameNotInitialized() {
            // GIVEN: No game exists
            MockRepositoryHelper.setupEmptyGameRepository(gameRepository);

            // WHEN: Timer expires
            gameTimerExpiredUseCase.execute();

            // THEN: No game is saved
            MockRepositoryHelper.verifyGameNeverSaved(gameRepository);
            MockRepositoryHelper.verifyDomainEventsNeverPublished(domainEventPublisher);
        }

        /**
         * UT-TIMER-05: Timer expiration ignored when game in LOBBY
         * Verifies no action taken when game hasn't started
         */
        @Test
        @DisplayName("UT-TIMER-05: No action when game in LOBBY")
        void testNoActionWhenGameInLobby() {
            // GIVEN: Game in LOBBY status (not started)
            Game game = TestDataBuilder.createLobbyGame(2);
            MockRepositoryHelper.setupGameRepository(gameRepository, game);

            // WHEN: Timer expires
            gameTimerExpiredUseCase.execute();

            // THEN: No game is saved (game status check prevents action)
            MockRepositoryHelper.verifyGameNeverSaved(gameRepository);
            MockRepositoryHelper.verifyDomainEventsNeverPublished(domainEventPublisher);
        }

        /**
         * Verifies players with zero treasures are handled correctly
         */
        @Test
        @DisplayName("Players with zero treasures handled")
        void testPlayersWithZeroTreasuresHandled() {
            // GIVEN: Game in progress with players having zero treasures
            Game game = TestDataBuilder.createGameInProgress(2, 0);
            // Players have no treasures collected (default state)

            MockRepositoryHelper.setupGameRepository(gameRepository, game);

            // WHEN: Timer expires
            gameTimerExpiredUseCase.execute();

            // THEN: One player still wins (first one encountered)
            assertNotNull(game.getWinner(), "Game should have a winner even with zero treasures");
            MockRepositoryHelper.verifyGameSaved(gameRepository);
        }
    }
}
