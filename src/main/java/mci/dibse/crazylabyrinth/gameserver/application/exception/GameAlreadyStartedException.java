package mci.dibse.crazylabyrinth.gameserver.application.exception;

/**
 * Exception thrown when a game has already started and an action requires it to not be started.
 */
public class GameAlreadyStartedException extends ApplicationException {

    public GameAlreadyStartedException(String message) {
        super(message);
    }
}

