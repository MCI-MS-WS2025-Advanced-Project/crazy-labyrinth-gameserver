package mci.dibse.crazylabyrinth.gameserver.application.command;

/**
 * Enum representing the types of commands in the application layer.
 */
public enum CommandType {

    /** Represents a command to connect a player to the game session. */
    CONNECT,

    /** Represents a command to disconnect a player from the game session. */
    DISCONNECT,

    /** Represents a command to start the game. */
    START_GAME,

    /** Represents a command to push a tile into the board. */
    PUSH_TILE,

    /** Represents a command to move a player's pawn. */
    MOVE_PAWN,

    /** Represents a command to toggle AI control for a player. */
    TOGGLE_AI,

    /** Represents a command to use the BEAM bonus. */
    USE_BEAM,

    /** Represents a command to use the SWAP bonus. */
    USE_SWAP,

    /** Represents a command to use the PUSH_FIXED bonus. */
    USE_PUSH_FIXED,

    /** Represents a command to use the PUSH_TWICE bonus. */
    USE_PUSH_TWICE,

    /** Represents a command to rotate the tile before pushing it. */
    ROTATE_TILE
}
