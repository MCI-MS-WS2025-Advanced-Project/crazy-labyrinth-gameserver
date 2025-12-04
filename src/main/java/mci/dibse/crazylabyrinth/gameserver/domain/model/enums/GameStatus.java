package mci.dibse.crazylabyrinth.gameserver.domain.model.enums;

/**
 * Enumeration representing the possible lifecycle states of a Crazy Labyrinth game.
 * <p>
 * A game progresses through these states in order: LOBBY -> IN_PROGRESS -> FINISHED.
 * </p>
 */
public enum GameStatus {

    /**
     * The game is in the lobby phase, waiting for players to join and the admin to start the game.
     */
    LOBBY,

    /**
     * The game is actively in progress with players taking turns.
     */
    IN_PROGRESS,

    /**
     * The game has ended and a winner has been determined.
     */
    FINISHED
}