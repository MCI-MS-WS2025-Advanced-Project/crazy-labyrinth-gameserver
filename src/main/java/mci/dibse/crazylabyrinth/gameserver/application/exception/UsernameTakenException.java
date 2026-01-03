package mci.dibse.crazylabyrinth.gameserver.application.exception;

/**
 * Exception thrown when a username is already taken by another player.
 */
public class UsernameTakenException extends ApplicationException {

    public UsernameTakenException(String message) {
        super(message);
    }
}

