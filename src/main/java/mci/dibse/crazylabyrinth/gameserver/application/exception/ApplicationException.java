package mci.dibse.crazylabyrinth.gameserver.application.exception;

import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.ErrorCode;

/**
 * Represents an application-level error with an associated error code.
 * This is the boundary between domain exceptions and presentation layer errors.
 */
public class ApplicationException extends RuntimeException {

    private final ErrorCode errorCode;

    public ApplicationException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public ApplicationException(ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}

