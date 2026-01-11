package mci.dibse.crazylabyrinth.gameserver.application.exception;

/**
 * Exception thrown when a player attempts to join a full lobby.
 */
public class LobbyFullException extends ApplicationException {

    public LobbyFullException(String message) {
        super(message);
    }
}

