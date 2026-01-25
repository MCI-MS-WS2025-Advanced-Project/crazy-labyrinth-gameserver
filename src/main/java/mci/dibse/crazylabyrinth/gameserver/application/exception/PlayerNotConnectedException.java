package mci.dibse.crazylabyrinth.gameserver.application.exception;

/**
 * Exception thrown when a player is not connected to the game server.
 */
public class PlayerNotConnectedException extends ApplicationException {

    public PlayerNotConnectedException(String message) {
        super(message);
    }
}

