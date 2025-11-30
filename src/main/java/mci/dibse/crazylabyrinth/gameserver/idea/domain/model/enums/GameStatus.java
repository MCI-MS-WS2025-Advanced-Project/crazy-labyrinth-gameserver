package mci.dibse.crazylabyrinth.gameserver.idea.domain.model.enums;

/**
 * Represents the status of a Crazy Labyrinth game instance.
 * <p>
 * Indicates whether the game is in the lobby phase, actively running, or finished.
 * Used to control allowed commands and game flow.
 * </p>
 */
public enum GameStatus {
    /**
     * Players are connecting. The game exists but hasn't started.
     * Only "Connect" and "Start Game" commands are allowed.
     */
    LOBBY,

    /**
     * The game is actively running.
     * Move, Push, and Bonus commands are allowed.
     */
    IN_PROGRESS,

    /**
     * A player has won. No further moves allowed.
     * The game is essentially read-only or waiting to be cleared.
     */
    FINISHED
}