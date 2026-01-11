package mci.dibse.crazylabyrinth.gameserver.application.exception;

/**
 * Exception thrown when a player does not have admin privileges for an action.
 */
public class NotAdminException extends ApplicationException {

    public NotAdminException(String message) {
        super(message);
    }
}

