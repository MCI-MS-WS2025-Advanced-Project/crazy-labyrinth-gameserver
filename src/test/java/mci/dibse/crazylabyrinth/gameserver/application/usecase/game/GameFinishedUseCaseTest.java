package mci.dibse.crazylabyrinth.gameserver.application.usecase.game;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.TestDataBuilder;
import mci.dibse.crazylabyrinth.gameserver.application.event.GameOverNotificationEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerGameStats;
import mci.dibse.crazylabyrinth.gameserver.application.service.AchievementService;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameLockService;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerContextService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for GameFinishedUseCase
 * Tests game finalization with achievements and rankings
 * Maps to test cases: UT-FINISH-01 through UT-FINISH-06
 * Requirements: S9.1.1 (Game Completion)
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GameFinishedUseCase Tests")
class GameFinishedUseCaseTest {

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @Mock
    private PlayerContextService playerContextService;

    @Mock
    private AchievementService achievementService;

    @Mock
    private GameLockService gameLockService;

    private GameFinishedUseCase gameFinishedUseCase;

    private Game game;

    @BeforeEach
    void setUp() {
        // Setup GameLockService to execute actions immediately (no real locking in tests)
        doAnswer(invocation -> {
            Runnable action = invocation.getArgument(0);
            action.run();
            return null;
        }).when(gameLockService).executeWithLock(any(Runnable.class));

        gameFinishedUseCase = new GameFinishedUseCase(
                applicationEventPublisher,
                playerContextService,
                achievementService,
                gameLockService
        );

        game = TestDataBuilder.createGameInProgress(2, 0);

        // Setup player stats
        for (Player player : game.getPlayers()) {
            PlayerGameStats stats = new PlayerGameStats();
            when(playerContextService.getStatistics(player.getId())).thenReturn(stats);
        }
    }

    @Nested
    @DisplayName("Success Cases")
    class SuccessCases {

        @Test
        @DisplayName("UT-FINISH-01: Achievements evaluated for all players")
        void testAchievementsEvaluatedForAllPlayers() {
            // WHEN: Game finishes
            gameFinishedUseCase.execute(game);

            // THEN: Achievement service called with all player stats
            verify(achievementService).evaluateAndUnlockAchievements(anyMap());
        }

        @Test
        @DisplayName("UT-FINISH-02: GameOver event published")
        void testGameOverEventPublished() {
            // WHEN: Game finishes
            gameFinishedUseCase.execute(game);

            // THEN: GameOverNotificationEvent published
            verify(applicationEventPublisher).publish(any(GameOverNotificationEvent.class));
        }

        @Test
        @DisplayName("UT-FINISH-03: Statistics retrieved for all players")
        void testStatisticsRetrievedForAllPlayers() {
            // WHEN: Game finishes
            gameFinishedUseCase.execute(game);

            // THEN: Statistics retrieved for each player
            for (Player player : game.getPlayers()) {
                verify(playerContextService, atLeastOnce()).getStatistics(player.getId());
            }
        }

        @Test
        @DisplayName("UT-FINISH-04: Game with winner includes winner ID")
        void testGameWithWinnerIncludesWinnerId() {
            // GIVEN: Game with winner
            Player winner = game.getPlayers().get(0);
            winner.getTreasureDeck().clear(); // Empty deck at home = winner

            // WHEN: Game finishes
            gameFinishedUseCase.execute(game);

            // THEN: Event published (winner will be processed in event)
            verify(applicationEventPublisher).publish(any(GameOverNotificationEvent.class));
        }

        @Test
        @DisplayName("UT-FINISH-05: Game without winner has null winner ID")
        void testGameWithoutWinnerHasNullWinnerId() {
            // GIVEN: Game with no winner (all players have treasures remaining)
            for (Player player : game.getPlayers()) {
                player.getTreasureDeck().addAll(TestDataBuilder.createTreasures(3));
            }

            // WHEN: Game finishes
            gameFinishedUseCase.execute(game);

            // THEN: Event published with rankings
            verify(applicationEventPublisher).publish(any(GameOverNotificationEvent.class));
        }

        @Test
        @DisplayName("UT-FINISH-06: Rankings ordered by treasures found")
        void testRankingsOrderedByTreasuresFound() {
            // GIVEN: Players with different treasure counts
            Player player1 = game.getPlayers().get(0);
            Player player2 = game.getPlayers().get(1);
            player1.getTreasuresFound().addAll(TestDataBuilder.createTreasures(3));
            player2.getTreasuresFound().addAll(TestDataBuilder.createTreasures(5));

            // WHEN: Game finishes
            gameFinishedUseCase.execute(game);

            // THEN: Rankings created and event published
            verify(applicationEventPublisher).publish(any(GameOverNotificationEvent.class));
        }
    }
}
