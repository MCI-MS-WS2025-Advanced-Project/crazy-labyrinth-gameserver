package mci.dibse.crazylabyrinth.gameserver.domain.exception;

/**
 * Base exception for all domain-level errors in the Crazy Labyrinth game.
 * <p>
 * Domain exceptions contain only business error messages.
 * Error code mapping happens at the presentation layer.
 * Subclasses represent specific error scenarios such as invalid moves, turn violations,
 * invalid pushes, unavailable bonuses, and general game errors.
 * </p>
 */
public abstract class GameException extends RuntimeException {

    /**
     * Constructs a GameException with the given message.
     * @param message the error message
     */
    protected GameException(String message) {
        super(message);
    }

    /**
     * Constructs a GameException with the given message and cause.
     * @param message the error message
     * @param cause the cause
     */
    protected GameException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Exception for invalid move actions.
     */
    public static class InvalidMoveException extends GameException {
        public InvalidMoveException(String message) {
            super(message);
        }
    }

    /**
     * Exception for actions taken when it's not the player's turn.
     */
    public static class NotYourTurnException extends GameException {
        public NotYourTurnException(String message) {
            super(message);
        }
    }

    /**
     * Exception for invalid push actions.
     */
    public static class InvalidPushException extends GameException {
        public InvalidPushException(String message) {
            super(message);
        }
    }

    /**
     * Exception for attempts to use unavailable bonuses.
     */
    public static class BonusNotAvailableException extends GameException {
        public BonusNotAvailableException(String message) {
            super(message);
        }
    }

    /**
     * Exception for general game errors not covered by other types.
     */
    public static class GeneralGameException extends GameException {
        public GeneralGameException(String message) {
            super(message);
        }
    }
}