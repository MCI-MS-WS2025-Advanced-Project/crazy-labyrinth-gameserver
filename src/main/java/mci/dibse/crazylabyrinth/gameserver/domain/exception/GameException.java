package mci.dibse.crazylabyrinth.gameserver.domain.exception;

/**
 * Abstract base class for all domain-level exceptions in the Crazy Labyrinth game.
 * <p>
 * Serves as a common parent for all game-specific exceptions that represent
 * domain rule violations and business logic failures. Extending classes define
 * specific error scenarios.
 * </p>
 */
public abstract class GameException extends RuntimeException {

    /**
     * Constructs a GameException with the specified error message.
     * @param message a descriptive message explaining the exception
     */
    protected GameException(String message) {
        super(message);
    }

    /**
     * Constructs a GameException with the specified error message and underlying cause.
     * @param message a descriptive message explaining the exception
     * @param cause the underlying exception that caused this exception
     */
    protected GameException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Exception indicating that a player attempted an invalid move action.
     * <p>
     * Thrown when a move would violate game rules, such as moving to an unreachable tile
     * or moving when not in the correct turn phase.
     * </p>
     */
    public static class InvalidMoveException extends GameException {
        /**
         * Constructs an InvalidMoveException with the specified error message.
         * @param message a description of why the move is invalid
         */
        public InvalidMoveException(String message) {
            super(message);
        }
    }

    /**
     * Exception indicating that an action was attempted when it is not the player's turn.
     * <p>
     * Thrown when a player tries to perform an action during another player's turn.
     * </p>
     */
    public static class NotYourTurnException extends GameException {
        /**
         * Constructs a NotYourTurnException with the specified error message.
         * @param message a description of the turn violation
         */
        public NotYourTurnException(String message) {
            super(message);
        }
    }

    /**
     * Exception indicating that an invalid push action was attempted on the board.
     * <p>
     * Thrown when a player attempts to push a fixed row/column, push out of bounds,
     * or immediately reverse the previous player's push.
     * </p>
     */
    public static class InvalidPushException extends GameException {
        /**
         * Constructs an InvalidPushException with the specified error message.
         * @param message a description of why the push is invalid
         */
        public InvalidPushException(String message) {
            super(message);
        }
    }

    /**
     * Exception indicating that a player attempted to use a bonus they do not have.
     * <p>
     * Thrown when a player tries to activate a bonus that is not in their available bonuses.
     * </p>
     */
    public static class BonusNotAvailableException extends GameException {
        /**
         * Constructs a BonusNotAvailableException with the specified error message.
         * @param message a description of the unavailable bonus
         */
        public BonusNotAvailableException(String message) {
            super(message);
        }
    }

    /**
     * Exception indicating a general game error not covered by other exception types.
     * <p>
     * Used for miscellaneous game rule violations and unexpected game state issues.
     * </p>
     */
    public static class GeneralGameException extends GameException {
        /**
         * Constructs a GeneralGameException with the specified error message.
         * @param message a description of the game error
         */
        public GeneralGameException(String message) {
            super(message);
        }
    }
}