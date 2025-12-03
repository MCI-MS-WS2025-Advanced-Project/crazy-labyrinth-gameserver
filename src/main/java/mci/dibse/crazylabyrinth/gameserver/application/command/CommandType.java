package mci.dibse.crazylabyrinth.gameserver.application.command;

/**
 * Enum representing the types of commands in the application layer.
 * <p>
 * This enum belongs in the application layer as it represents application-level
 * command types, not presentation concerns. Commands flow from presentation to
 * application, so this enum is properly placed here.
 * </p>
 * <p>
 * Fixes Issue #1: Application Layer Dependency Violation
 * Previously in presentation layer, causing application → presentation dependency.
 * </p>
 */
public enum CommandType {
    /** Connect a player to the game session */
    CONNECT,

    /** Disconnect a player from the game session */
    DISCONNECT,

    /** Start the game */
    START_GAME,

    /** Push a tile into the board */
    PUSH_TILE,

    /** Move a player's pawn */
    MOVE_PAWN,

    /** Toggle AI control for a player */
    TOGGLE_AI,

    /** Use the BEAM bonus */
    USE_BEAM,

    /** Use the SWAP bonus */
    USE_SWAP,

    /** Use the PUSH_FIXED bonus */
    USE_PUSH_FIXED,

    /** Use the PUSH_TWICE bonus */
    USE_PUSH_TWICE
}

