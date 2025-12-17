package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.event.AchievementUnlockedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerGameStats;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.AchievementType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Service for managing achievement unlocking and checking.
 * <p>
 * Tracks which achievements each player has unlocked and evaluates achievement conditions
 * based on player statistics. Achievements are an application-layer concern as they are
 * not part of the core labyrinth game rules.
 * </p>
 */
@Service
public class AchievementService {

    private static final Logger log = LoggerFactory.getLogger(AchievementService.class);

    /**
     * Map of player ID to set of unlocked achievements.
     */
    private final Map<String, Set<AchievementType>> unlockedAchievements = new HashMap<>();

    /**
     * Spring application event publisher for publishing achievement events.
     */
    private final ApplicationEventPublisher eventPublisher;

    public AchievementService(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    /**
     * Resets all achievement data (typically called when a new game starts).
     */
    public void resetAllAchievements() {
        unlockedAchievements.clear();
    }

    /**
     * Gets the set of achievements unlocked by a player.
     * @param playerId the player ID
     * @return the set of unlocked achievements
     */
    public Set<AchievementType> getUnlockedAchievements(String playerId) {
        return unlockedAchievements.getOrDefault(playerId, new HashSet<>());
    }

    /**
     * Checks if a player has unlocked a specific achievement.
     * @param playerId the player ID
     * @param achievement the achievement type
     * @return true if the achievement is unlocked
     */
    public boolean hasAchievement(String playerId, AchievementType achievement) {
        return getUnlockedAchievements(playerId).contains(achievement);
    }

    /**
     * Unlocks an achievement for a player and publishes an event.
     * @param playerId the player ID
     * @param achievement the achievement to unlock
     */
    public void unlockAchievement(String playerId, AchievementType achievement) {
        Set<AchievementType> achievements = unlockedAchievements.computeIfAbsent(
                playerId,
                _ -> new HashSet<>()
        );

        if (achievements.add(achievement)) {
            log.info("Player {} unlocked achievement: {}", playerId, achievement);

            AchievementUnlockedEvent event = new AchievementUnlockedEvent(playerId, achievement);
            eventPublisher.publishEvent(event);
        }
    }

    /**
     * Checks and unlocks achievements at game end based on all players' statistics.
     * Awards RUNNER to the player with the most steps taken.
     * Awards PUSHER to the player with the most tiles pushed.
     *
     * @param playerStats map of player IDs to their game statistics
     */
    public void evaluateAndUnlockAchievements(Map<String, PlayerGameStats> playerStats) {
        if (playerStats.isEmpty()) {
            return;
        }

        // Find player with most steps - RUNNER achievement
        String mostStepsPlayerId = playerStats.entrySet().stream()
                .max(Comparator.comparingInt(e -> e.getValue().getStepsTaken()))
                .map(Map.Entry::getKey)
                .orElse(null);

        if (mostStepsPlayerId != null) {
            int maxSteps = playerStats.get(mostStepsPlayerId).getStepsTaken();
            if (maxSteps > 0) {
                unlockAchievement(mostStepsPlayerId, AchievementType.RUNNER);
                log.info("RUNNER achievement awarded to player {} with {} steps", mostStepsPlayerId, maxSteps);
            }
        }

        // Find player with most tile pushes - PUSHER achievement
        String mostPushesPlayerId = playerStats.entrySet().stream()
                .max(Comparator.comparingInt(e -> e.getValue().getTilesPushed()))
                .map(Map.Entry::getKey)
                .orElse(null);

        if (mostPushesPlayerId != null) {
            int maxPushes = playerStats.get(mostPushesPlayerId).getTilesPushed();
            if (maxPushes > 0) {
                unlockAchievement(mostPushesPlayerId, AchievementType.PUSHER);
                log.info("PUSHER achievement awarded to player {} with {} pushes", mostPushesPlayerId, maxPushes);
            }
        }
    }
}