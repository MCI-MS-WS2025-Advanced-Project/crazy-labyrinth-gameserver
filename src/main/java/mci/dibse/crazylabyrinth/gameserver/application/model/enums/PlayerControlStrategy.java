package mci.dibse.crazylabyrinth.gameserver.application.model.enums;

/**
 * Represents who/what is controlling a player's actions.
 * <p>
 * This is an application-layer concept - the domain doesn't care about this.
 * The domain only enforces game rules; the application layer determines
 * whether moves come from humans, AI, or other sources.
 * </p>
 */
public enum PlayerControlStrategy {
    /**
     * Controlled by a connected human player via WebSocket.
     */
    HUMAN,

    /**
     * Controlled by AI (disconnected player or manual toggle).
     */
    AI,
}

