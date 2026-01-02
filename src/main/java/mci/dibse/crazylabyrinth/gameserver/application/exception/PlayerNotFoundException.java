package mci.dibse.crazylabyrinth.gameserver.application.exception;

/**
 * Exception thrown when a player is not found in the game.
 */
public class PlayerNotFoundException extends ApplicationException {

    public PlayerNotFoundException(String message) {
        super(message);
    }
}

