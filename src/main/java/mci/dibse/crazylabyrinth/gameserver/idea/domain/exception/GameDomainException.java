package mci.dibse.crazylabyrinth.gameserver.idea.domain.exception;

import lombok.Getter;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.ErrorCode;

/**
 * Base exception for all domain-level errors in the Crazy Labyrinth game.
 * <p>
 * Associates an {@link ErrorCode} with each exception for API error handling.
 * Subclasses represent specific error scenarios such as invalid moves, turn violations,
 * invalid pushes, unavailable bonuses, and general game errors.
 * </p>
 */
@Getter
public abstract class GameDomainException extends RuntimeException {
    /**
     * The error code associated with this exception.
     * Used to identify the type of error for API responses and error handling.
     */
    private final ErrorCode errorCode;

    /**
     * Constructs a GameDomainException with the given error code and message.
     * @param errorCode the error code
     * @param message the error message
     */
    protected GameDomainException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    /**
     * Exception for invalid move actions.
     */
    public static class InvalidMoveException extends GameDomainException {
        public InvalidMoveException(String message) {
            super(ErrorCode.INVALID_MOVE, message);
        }
    }

    /**
     * Exception for actions taken when it's not the player's turn.
     */
    public static class NotYourTurnException extends GameDomainException {
        public NotYourTurnException(String message) {
            super(ErrorCode.NOT_YOUR_TURN, message);
        }
    }

    /**
     * Exception for invalid push actions.
     */
    public static class InvalidPushException extends GameDomainException {
        public InvalidPushException(String message) {
            super(ErrorCode.INVALID_PUSH, message);
        }
    }

    /**
     * Exception for attempts to use unavailable bonuses.
     */
    public static class BonusNotAvailableException extends GameDomainException {
        public BonusNotAvailableException(String message) {
            super(ErrorCode.BONUS_NOT_AVAILABLE, message);
        }
    }

    /**
     * Exception for general game errors not covered by other types.
     */
    public static class GeneralGameException extends GameDomainException {
        public GeneralGameException(String message) {
            super(ErrorCode.GENERAL, message);
        }
    }
}