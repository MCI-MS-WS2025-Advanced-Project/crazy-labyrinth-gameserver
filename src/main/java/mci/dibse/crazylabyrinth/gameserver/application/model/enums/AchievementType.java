package mci.dibse.crazylabyrinth.gameserver.application.model.enums;

/**
 * Application-layer enum representing achievement types.
 * <p>
 * This enum is part of the application layer boundary, preventing the application
 * layer from depending on presentation or domain layers.
 * </p>
 * <p>
 * Follows Clean Architecture principles - application layer should not depend on
 * presentation layer.
 * </p>
 */
public enum AchievementType {
    RUNNER,
    PUSHER,
    BLOCKER,
    TIME_WASTER,
    HATTRICK
}

