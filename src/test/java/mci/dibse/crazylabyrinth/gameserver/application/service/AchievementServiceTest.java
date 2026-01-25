package mci.dibse.crazylabyrinth.gameserver.application.service;

import static org.junit.jupiter.api.Assertions.*;

import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerGameStats;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.AchievementType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;

/**
 * Unit tests for AchievementService
 * Tests achievement detection and unlocking
 * Maps to test cases: UT-ACHIEVE-01 through UT-ACHIEVE-10
 * Requirements: S15.1.1 (Achievement System)
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AchievementService Tests")
class AchievementServiceTest {

    private AchievementService achievementService;

    @BeforeEach
    void setUp() {
        achievementService = new AchievementService();
    }

    @Nested
    @DisplayName("Achievement Unlocking")
    class AchievementUnlockingTests {

        @Test
        @DisplayName("UT-ACHIEVE-01: Achievements tracked during evaluation")
        void testAchievementsTrackedDuringEvaluation() {
            // GIVEN: Player stats (only one player with steps and pushes)
            Map<String, PlayerGameStats> stats = new HashMap<>();
            PlayerGameStats stats1 = new PlayerGameStats();
            stats1.setStepsTaken(50);
            stats1.setTilesPushed(10);
            stats.put("player-1", stats1);

            // WHEN: Evaluate achievements
            var events = achievementService.evaluateAndUnlockAchievements(stats);

            // THEN: Achievement tracked and events returned (gets both RUNNER and PUSHER)
            assertTrue(achievementService.hasAchievement("player-1", AchievementType.RUNNER));
            assertTrue(achievementService.hasAchievement("player-1", AchievementType.PUSHER));
            assertEquals(2, events.size());
        }

        @Test
        @DisplayName("UT-ACHIEVE-02: Duplicate evaluation doesn't create duplicate events")
        void testDuplicateEvaluationDoesntCreateDuplicateEvents() {
            // GIVEN: Player stats (only one player with steps and pushes)
            Map<String, PlayerGameStats> stats = new HashMap<>();
            PlayerGameStats stats1 = new PlayerGameStats();
            stats1.setStepsTaken(50);
            stats1.setTilesPushed(10);
            stats.put("player-1", stats1);

            // WHEN: Evaluate achievements twice
            var events1 = achievementService.evaluateAndUnlockAchievements(stats);
            var events2 = achievementService.evaluateAndUnlockAchievements(stats);

            // THEN: First evaluation returns 2 events (RUNNER + PUSHER), second returns empty (already unlocked)
            assertEquals(2, events1.size());
            assertEquals(0, events2.size());
        }

        @Test
        @DisplayName("UT-ACHIEVE-03: Player can unlock multiple achievements")
        void testPlayerCanUnlockMultipleAchievements() {
            // GIVEN: Player with highest steps and pushes
            Map<String, PlayerGameStats> stats = new HashMap<>();
            PlayerGameStats stats1 = new PlayerGameStats();
            stats1.setStepsTaken(50);
            stats1.setTilesPushed(20);
            stats.put("player-1", stats1);

            // WHEN: Evaluate achievements
            var events = achievementService.evaluateAndUnlockAchievements(stats);

            // THEN: Player has both achievements
            assertTrue(achievementService.hasAchievement("player-1", AchievementType.RUNNER));
            assertTrue(achievementService.hasAchievement("player-1", AchievementType.PUSHER));
            assertEquals(2, events.size());
        }

        @Test
        @DisplayName("UT-ACHIEVE-04: Reset clears all achievements")
        void testResetClearsAllAchievements() {
            // GIVEN: Player has achievements
            Map<String, PlayerGameStats> stats = new HashMap<>();
            PlayerGameStats stats1 = new PlayerGameStats();
            stats1.setStepsTaken(50);
            stats1.setTilesPushed(10);
            stats.put("player-1", stats1);

            achievementService.evaluateAndUnlockAchievements(stats);
            assertTrue(achievementService.hasAchievement("player-1", AchievementType.RUNNER));

            // WHEN: Reset
            achievementService.resetAllAchievements();

            // THEN: Achievement cleared
            assertFalse(achievementService.hasAchievement("player-1", AchievementType.RUNNER));
            assertEquals(0, achievementService.getUnlockedAchievements("player-1").size());
        }
    }

    @Nested
    @DisplayName("End-Game Achievement Evaluation")
    class EndGameEvaluationTests {

        @Test
        @DisplayName("UT-ACHIEVE-05: RUNNER awarded to player with most steps")
        void testRunnerAwardedToPlayerWithMostSteps() {
            // GIVEN: Player stats with different step counts
            Map<String, PlayerGameStats> stats = new HashMap<>();

            PlayerGameStats stats1 = new PlayerGameStats();
            stats1.setStepsTaken(50);
            stats1.setTilesPushed(10);
            stats.put("player-1", stats1);

            PlayerGameStats stats2 = new PlayerGameStats();
            stats2.setStepsTaken(30);
            stats2.setTilesPushed(20);
            stats.put("player-2", stats2);

            // WHEN: Evaluate achievements
            var events = achievementService.evaluateAndUnlockAchievements(stats);

            // THEN: Player 1 gets RUNNER
            assertTrue(achievementService.hasAchievement("player-1", AchievementType.RUNNER));
            assertFalse(achievementService.hasAchievement("player-2", AchievementType.RUNNER));

            // AND: Event returned for orchestrated delivery
            assertEquals(1, events.stream()
                    .filter(e -> e.getAchievementType() == AchievementType.RUNNER)
                    .count());
            assertTrue(events.stream()
                    .anyMatch(e -> e.getPlayerId().equals("player-1") &&
                            e.getAchievementType() == AchievementType.RUNNER));
        }

        @Test
        @DisplayName("UT-ACHIEVE-06: PUSHER awarded to player with most pushes")
        void testPusherAwardedToPlayerWithMostPushes() {
            // GIVEN: Player stats with different push counts
            Map<String, PlayerGameStats> stats = new HashMap<>();

            PlayerGameStats stats1 = new PlayerGameStats();
            stats1.setStepsTaken(30);
            stats1.setTilesPushed(15);
            stats.put("player-1", stats1);

            PlayerGameStats stats2 = new PlayerGameStats();
            stats2.setStepsTaken(50);
            stats2.setTilesPushed(25);
            stats.put("player-2", stats2);

            // WHEN: Evaluate achievements
            var events = achievementService.evaluateAndUnlockAchievements(stats);

            // THEN: Player 2 gets PUSHER
            assertFalse(achievementService.hasAchievement("player-1", AchievementType.PUSHER));
            assertTrue(achievementService.hasAchievement("player-2", AchievementType.PUSHER));

            // AND: Event returned for orchestrated delivery
            assertEquals(1, events.stream()
                    .filter(e -> e.getAchievementType() == AchievementType.PUSHER)
                    .count());
            assertTrue(events.stream()
                    .anyMatch(e -> e.getPlayerId().equals("player-2") &&
                            e.getAchievementType() == AchievementType.PUSHER));
        }

        @Test
        @DisplayName("UT-ACHIEVE-07: Same player can win both achievements")
        void testSamePlayerCanWinBothAchievements() {
            // GIVEN: One player with most steps and pushes
            Map<String, PlayerGameStats> stats = new HashMap<>();

            PlayerGameStats stats1 = new PlayerGameStats();
            stats1.setStepsTaken(50);
            stats1.setTilesPushed(25);
            stats.put("player-1", stats1);

            PlayerGameStats stats2 = new PlayerGameStats();
            stats2.setStepsTaken(30);
            stats2.setTilesPushed(15);
            stats.put("player-2", stats2);

            // WHEN: Evaluate achievements
            var events = achievementService.evaluateAndUnlockAchievements(stats);

            // THEN: Player 1 gets both
            assertTrue(achievementService.hasAchievement("player-1", AchievementType.RUNNER));
            assertTrue(achievementService.hasAchievement("player-1", AchievementType.PUSHER));

            // AND: Both events returned for orchestrated delivery
            assertEquals(2, events.size());
            assertTrue(events.stream()
                    .anyMatch(e -> e.getPlayerId().equals("player-1") &&
                            e.getAchievementType() == AchievementType.RUNNER));
            assertTrue(events.stream()
                    .anyMatch(e -> e.getPlayerId().equals("player-1") &&
                            e.getAchievementType() == AchievementType.PUSHER));
        }

        @Test
        @DisplayName("UT-ACHIEVE-08: No achievement if zero steps")
        void testNoAchievementIfZeroSteps() {
            // GIVEN: All players with zero steps
            Map<String, PlayerGameStats> stats = new HashMap<>();

            PlayerGameStats stats1 = new PlayerGameStats();
            stats1.setStepsTaken(0);
            stats1.setTilesPushed(10);
            stats.put("player-1", stats1);

            // WHEN: Evaluate achievements
            var events = achievementService.evaluateAndUnlockAchievements(stats);

            // THEN: No RUNNER achievement awarded
            assertFalse(achievementService.hasAchievement("player-1", AchievementType.RUNNER));

            // AND: No RUNNER event returned
            assertFalse(events.stream()
                    .anyMatch(e -> e.getAchievementType() == AchievementType.RUNNER));
        }

        @Test
        @DisplayName("UT-ACHIEVE-09: No achievement if zero pushes")
        void testNoAchievementIfZeroPushes() {
            // GIVEN: All players with zero pushes
            Map<String, PlayerGameStats> stats = new HashMap<>();

            PlayerGameStats stats1 = new PlayerGameStats();
            stats1.setStepsTaken(10);
            stats1.setTilesPushed(0);
            stats.put("player-1", stats1);

            // WHEN: Evaluate achievements
            var events = achievementService.evaluateAndUnlockAchievements(stats);

            // THEN: No PUSHER achievement awarded
            assertFalse(achievementService.hasAchievement("player-1", AchievementType.PUSHER));

            // AND: No PUSHER event returned
            assertFalse(events.stream()
                    .anyMatch(e -> e.getAchievementType() == AchievementType.PUSHER));
        }

        @Test
        @DisplayName("UT-ACHIEVE-10: Empty stats map returns empty list")
        void testEmptyStatsMapReturnsEmptyList() {
            // GIVEN: Empty stats
            Map<String, PlayerGameStats> stats = new HashMap<>();

            // WHEN: Evaluate achievements
            var events = achievementService.evaluateAndUnlockAchievements(stats);

            // THEN: No events returned (evaluateAndUnlockAchievements returns events directly now)
            assertTrue(events.isEmpty());
        }
    }
}
