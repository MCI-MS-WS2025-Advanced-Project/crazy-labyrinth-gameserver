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
     * @param gameId the game ID
     * @param playerId the player ID
     * @param achievement the achievement to unlock
     */
    public void unlockAchievement(String gameId, String playerId, AchievementType achievement) {
        Set<AchievementType> achievements = unlockedAchievements.computeIfAbsent(
                playerId,
                _ -> new HashSet<>()
        );

        if (achievements.add(achievement)) {
            log.info("Player {} unlocked achievement: {}", playerId, achievement);

            AchievementUnlockedEvent event = new AchievementUnlockedEvent(gameId, playerId, achievement);
            eventPublisher.publishEvent(event);
        }
    }

    /**
     * Checks and unlocks achievements based on player statistics.
     * This should be called periodically during gameplay or at game end.
     *
     * @param gameId the game ID
     * @param playerId the player ID
     * @param stats the player's current statistics
     */
    public void checkAndUnlockAchievements(String gameId, String playerId, PlayerGameStats stats) {

        // RUNNER: Take 50+ steps
        if (stats.getStepsTaken() >= 50 && !hasAchievement(playerId, AchievementType.RUNNER)) {
            unlockAchievement(gameId, playerId, AchievementType.RUNNER);
        }

        // PUSHER: Push 30+ tiles
        if (stats.getTilesPushed() >= 30 && !hasAchievement(playerId, AchievementType.PUSHER)) {
            unlockAchievement(gameId, playerId, AchievementType.PUSHER);
        }

        // HATTRICK: Collect 3+ treasures
        if (stats.getTreasuresCollected() >= 3 && !hasAchievement(playerId, AchievementType.HATTRICK)) {
            unlockAchievement(gameId, playerId, AchievementType.HATTRICK);
        }
    }
}