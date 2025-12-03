package mci.dibse.crazylabyrinth.gameserver.presentation.exception;

/**
 * Exception thrown when validation of input data fails.
 * This is an infrastructure-level exception used in the presentation layer
 * for request validation before reaching the application layer.
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}

