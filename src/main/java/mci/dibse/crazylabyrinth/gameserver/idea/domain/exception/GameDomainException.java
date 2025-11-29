package mci.dibse.crazylabyrinth.gameserver.idea.domain.exception;

import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.ErrorCode;

public abstract class GameDomainException extends RuntimeException {
    private final ErrorCode errorCode;

    protected GameDomainException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public static class InvalidMoveException extends GameDomainException {
        public InvalidMoveException(String message) {
            super(ErrorCode.INVALID_MOVE, message);
        }
    }

    public static class NotYourTurnException extends GameDomainException {
        public NotYourTurnException(String message) {
            super(ErrorCode.NOT_YOUR_TURN, message);
        }
    }

    public static class InvalidPushException extends GameDomainException {
        public InvalidPushException(String message) {
            super(ErrorCode.INVALID_PUSH, message);
        }
    }

    public static class BonusNotAvailableException extends GameDomainException {
        public BonusNotAvailableException(String message) {
            super(ErrorCode.BONUS_NOT_AVAILABLE, message);
        }
    }

    public static class GeneralGameException extends GameDomainException {
        public GeneralGameException(String message) {
            super(ErrorCode.GENERAL, message);
        }
    }
}