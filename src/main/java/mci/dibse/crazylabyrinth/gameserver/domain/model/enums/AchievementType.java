package mci.dibse.crazylabyrinth.gameserver.domain.model.enums;

/**
 * Enumeration representing the various achievements a player can earn during gameplay.
 * <p>
 * Achievements are awarded based on specific performance metrics and accomplishments.
 * </p>
 */
public enum AchievementType {

    /**
     * Awarded to the player who covers the most distance during the game.
     */
    RUNNER,

    /**
     * Awarded to the player who performs the most push actions during the game.
     */
    PUSHER,

    /**
     * Awarded to the player who successfully blocks or impedes opponents the most.
     */
    BLOCKER,

    /**
     * Awarded to the player who wastes the most time during gameplay.
     */
    TIME_WASTER,

    /**
     * Awarded to the player who achieves three consecutive successful actions or objectives.
     */
    HATTRICK
}
