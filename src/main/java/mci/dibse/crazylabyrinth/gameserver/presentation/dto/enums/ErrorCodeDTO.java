package mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums;

/**
 * Enumeration of error codes sent to clients for failed actions.
 * <p>
 * Provides specific error codes for different failure scenarios to enable
 * better error handling and client-side error messages.
 * Codes are mapped from domain and application exceptions by the presentation layer.
 * </p>
 */
public enum ErrorCodeDTO {
    /**
     * Generic error when no specific error code applies.
     */
    GENERAL,
    /**
     * Error indicating an invalid move attempt by the player.
     */
    INVALID_MOVE,
    /**
     * Error indicating it is not the player's turn to act.
     */
    NOT_YOUR_TURN,
    /**
     * Error indicating an invalid push action was attempted.
     */
    INVALID_PUSH,
    /**
     * Error indicating that no bonus items are available to collect.
     */
    BONUS_NOT_AVAILABLE,
    /**
     * Error indicating that the game lobby is already full.
     */
    LOBBY_FULL,
    /**
     * Error indicating that the game has already started and cannot accept new players.
     */
    GAME_ALREADY_STARTED,
    /**
     * Error indicating that the player does not have admin privileges for the requested action.
     */
    NOT_ADMIN,
    /**
     * Error indicating that the command sent by the client is invalid or unrecognized.
     */
    INVALID_COMMAND,
    /**
     * Error indicating that the chosen username is already taken by another player.
     */
    USERNAME_TAKEN,
    /**
     * Error indicating that the specified player was not found in the game.
     */
    PLAYER_NOT_FOUND,
    /**
     * Error indicating that the player is not connected to the game server.
     */
    PLAYER_NOT_CONNECTED
}
