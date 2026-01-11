package mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums;

/**
 * Enumeration of all possible command types in the WebSocket API.
 * <p>
 * This enum is used in the presentation layer for JSON deserialization
 * and command routing.
 * </p>
 */
public enum CommandTypeDTO {
    CONNECT,
    DISCONNECT,
    START_GAME,
    ROTATE_TILE,
    PUSH_TILE,
    MOVE_PAWN,
    TOGGLE_AI,
    USE_BEAM,
    USE_SWAP,
    USE_PUSH_FIXED,
    USE_PUSH_TWICE
}

