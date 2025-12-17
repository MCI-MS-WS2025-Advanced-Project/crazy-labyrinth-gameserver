package mci.dibse.crazylabyrinth.gameserver.presentation.exception;

/**
 * Exception thrown when validation of input data fails in the presentation layer.
 * <p>
 * Used for request validation failures before data reaches the application layer.
 * Provides a clear distinction between presentation-layer validation errors and
 * application or domain logic errors.
 * </p>
 */
public class ValidationException extends RuntimeException {

    /**
     * Constructs a ValidationException with an error message.
     * @param message a description of the validation failure
     */
    public ValidationException(String message) {
        super(message);
    }

    /**
     * Constructs a ValidationException with an error message and underlying cause.
     * @param message a description of the validation failure
     * @param cause the underlying exception that caused this validation error
     */
    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}

