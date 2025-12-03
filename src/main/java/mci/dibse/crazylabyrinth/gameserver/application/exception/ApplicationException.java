package mci.dibse.crazylabyrinth.gameserver.application.exception;

/**
 * Represents an application-level error.
 * This is the boundary between domain exceptions and presentation layer.
 * Error code mapping to API ErrorCodes happens in the presentation layer.
 */
public class ApplicationException extends RuntimeException {

    public ApplicationException(String message) {
        super(message);
    }

    public ApplicationException(String message, Throwable cause) {
        super(message, cause);
    }
}

