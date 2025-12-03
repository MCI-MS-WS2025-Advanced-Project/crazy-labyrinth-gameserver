package mci.dibse.crazylabyrinth.gameserver.application.exception;

/**
 * Exception representing application-level errors.
 * <p>
 * Serves as the boundary between domain exceptions and the presentation layer.
 * Application-level errors include use case violations, orchestration failures,
 * and infrastructure issues that occur during command execution.
 * Error code mapping to API error codes is handled by the presentation layer.
 * </p>
 */
public class ApplicationException extends RuntimeException {

    /**
     * Constructs an ApplicationException with an error message.
     * @param message a description of the application error
     */
    public ApplicationException(String message) {
        super(message);
    }

    /**
     * Constructs an ApplicationException with an error message and underlying cause.
     * @param message a description of the application error
     * @param cause the underlying exception that caused this error
     */
    public ApplicationException(String message, Throwable cause) {
        super(message, cause);
    }
}
