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
    GENERAL
}
