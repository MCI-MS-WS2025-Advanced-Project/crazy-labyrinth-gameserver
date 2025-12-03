package mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums;

/**
 * Enum for parsing command type from JSON WebSocket messages.
 * <p>
 * <b>PRESENTATION LAYER ONLY</b>: This enum exists solely for deserializing
 * the "type" field from incoming JSON messages. It is NOT used by application
 * layer commands.
 * </p>
 * <p>
 * The application layer has its own CommandType enum in
 * {@code mci.dibse.crazylabyrinth.gameserver.application.command.CommandType}.
 * This separation maintains proper layer boundaries while allowing JSON
 * deserialization at the presentation layer.
 * </p>
 * <p>
 * Usage: Only in {@link mci.dibse.crazylabyrinth.gameserver.presentation.GameWebSocketHandler}
 * for routing incoming WebSocket messages.
 * </p>
 *
 * @see mci.dibse.crazylabyrinth.gameserver.application.command.CommandType
 */
public enum CommandType {
    CONNECT,
    DISCONNECT,
    START_GAME,
    PUSH_TILE,
    MOVE_PAWN,
    TOGGLE_AI,
    USE_BEAM,
    USE_SWAP,
    USE_PUSH_FIXED,
    USE_PUSH_TWICE
}
