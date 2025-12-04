package mci.dibse.crazylabyrinth.gameserver.application.event;

import lombok.Getter;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.AchievementType;

/**
 * Application event indicating that a player has unlocked an achievement.
 * <p>
 * This is an application-layer concern as achievements are not part of the core
 * domain game logic. This event is published when a player meets the criteria
 * for an achievement based on tracked statistics.
 * </p>
 */
@Getter
public class AchievementUnlockedEvent extends ApplicationEvent {

    /**
     * The ID of the game in which the achievement was unlocked.
     */
    private final String gameId;

    /**
     * The ID of the player who unlocked the achievement.
     */
    private final String playerId;

    /**
     * The type of achievement that was unlocked.
     */
    private final AchievementType achievementType;

    /**
     * Constructs an AchievementUnlockedEvent for the specified achievement unlock.
     * @param gameId the ID of the game
     * @param playerId the ID of the player who unlocked the achievement
     * @param achievementType the type of achievement unlocked
     */
    public AchievementUnlockedEvent(String gameId, String playerId, AchievementType achievementType) {
        super();
        this.gameId = gameId;
        this.playerId = playerId;
        this.achievementType = achievementType;
    }
}

