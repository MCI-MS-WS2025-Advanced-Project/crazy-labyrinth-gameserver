package mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums;

/**
 * Comprehensive error codes for the game server.
 * <p>
 * Provides specific error codes for different failure scenarios to enable
 * better error handling and client-side error messages.
 * </p>
 * <p>
 * Addresses Issue #3.2: Insufficient Error Handling
 * </p>
 */
public enum ErrorCode {
    // General Errors (1xxx)
    /** Generic error when no specific error applies. */
    GENERAL,
    /** Internal server error - unexpected exception. */
    INTERNAL_ERROR,
    /** Request validation failed. */
    VALIDATION_ERROR,
    /** Invalid JSON format or structure. */
    INVALID_REQUEST_FORMAT,
    /** Command not recognized. */
    UNKNOWN_COMMAND,

    // Authentication/Connection Errors (2xxx)
    /** Player not authenticated. */
    NOT_AUTHENTICATED,
    /** Player already connected. */
    ALREADY_CONNECTED,
    /** Username already taken. */
    USERNAME_TAKEN,
    /** Invalid username format. */
    INVALID_USERNAME,
    /** Player not found. */
    PLAYER_NOT_FOUND,
    /** Session expired or invalid. */
    SESSION_INVALID,

    // Game State Errors (3xxx)
    /** Game not found. */
    GAME_NOT_FOUND,
    /** Game has not started yet. */
    GAME_NOT_STARTED,
    /** Game is already finished. */
    GAME_FINISHED,
    /** Game is full - cannot join. */
    LOBBY_FULL,
    /** Not enough players to start. */
    NOT_ENOUGH_PLAYERS,
    /** Only admin can perform this action. */
    NOT_ADMIN,
    /** Game is in wrong state for this action. */
    WRONG_GAME_STATE,

    // Gameplay Errors (4xxx)
    /** Invalid move - path blocked or invalid. */
    INVALID_MOVE,
    /** It's not your turn. */
    NOT_YOUR_TURN,
    /** Invalid push - fixed row/column or out of bounds. */
    INVALID_PUSH,
    /** Cannot reverse previous push. */
    CANNOT_REVERSE_PUSH,
    /** Wrong turn phase - expected push/move. */
    WRONG_TURN_PHASE,
    /** Invalid coordinates - out of bounds. */
    INVALID_COORDINATES,
    /** Invalid tile rotation. */
    INVALID_TILE_ROTATION,

    // Bonus Errors (5xxx)
    /** Bonus not available. */
    BONUS_NOT_AVAILABLE,
    /** Invalid bonus usage. */
    INVALID_BONUS_USAGE,
    /** Target player not found for swap. */
    INVALID_SWAP_TARGET,
    /** Invalid beam target. */
    INVALID_BEAM_TARGET,

    // Configuration Errors (6xxx)
    /** Invalid board size. */
    INVALID_BOARD_SIZE,
    /** Invalid treasure count. */
    INVALID_TREASURE_COUNT,
    /** Invalid bonus count. */
    INVALID_BONUS_COUNT,
    /** Invalid game duration. */
    INVALID_GAME_DURATION,

    // Rate Limiting (7xxx)
    /** Too many requests. */
    RATE_LIMIT_EXCEEDED,
    /** Command sent too quickly. */
    COMMAND_TOO_FAST
}
