package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.event.AchievementUnlockedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerGameStats;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.AchievementType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
     * Checks and unlocks achievements at game end based on all players' statistics.
     * Awards RUNNER to the player with the most steps taken.
     * Awards PUSHER to the player with the most tiles pushed.
     *
     * @param playerStats map of player IDs to their game statistics
     * @return list of AchievementUnlockedEvents for orchestrated delivery
     */
    public List<AchievementUnlockedEvent> evaluateAndUnlockAchievements(Map<String, PlayerGameStats> playerStats) {
        List<AchievementUnlockedEvent> events = new ArrayList<>();

        if (playerStats.isEmpty()) {
            return events;
        }

        // Find player with most steps - RUNNER achievement
        String mostStepsPlayerId = playerStats.entrySet().stream()
                .max(Comparator.comparingInt(e -> e.getValue().getStepsTaken()))
                .map(Map.Entry::getKey)
                .orElse(null);

        if (mostStepsPlayerId != null) {
            int maxSteps = playerStats.get(mostStepsPlayerId).getStepsTaken();
            if (maxSteps > 0) {
                AchievementUnlockedEvent event = unlockAchievementAndReturnEvent(mostStepsPlayerId, AchievementType.RUNNER);
                if (event != null) {
                    events.add(event);
                }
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
                AchievementUnlockedEvent event = unlockAchievementAndReturnEvent(mostPushesPlayerId, AchievementType.PUSHER);
                if (event != null) {
                    events.add(event);
                }
                log.info("PUSHER achievement awarded to player {} with {} pushes", mostPushesPlayerId, maxPushes);
            }
        }

        return events;
    }

    /**
     * Unlocks an achievement for a player and returns the event (without publishing).
     * Used for orchestrated event delivery.
     * @param playerId the player ID
     * @param achievement the achievement to unlock
     * @return the AchievementUnlockedEvent if newly unlocked, null if already had it
     */
    private AchievementUnlockedEvent unlockAchievementAndReturnEvent(String playerId, AchievementType achievement) {
        Set<AchievementType> achievements = unlockedAchievements.computeIfAbsent(
                playerId,
                _ -> new HashSet<>()
        );

        if (achievements.add(achievement)) {
            log.debug("Player {} unlocked achievement: {}", playerId, achievement);
            return new AchievementUnlockedEvent(playerId, achievement);
        }
        return null;
    }
}