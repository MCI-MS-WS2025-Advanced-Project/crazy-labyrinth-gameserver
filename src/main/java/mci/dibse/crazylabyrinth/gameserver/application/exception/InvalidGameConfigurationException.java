package mci.dibse.crazylabyrinth.gameserver.application.exception;

/**
 * Exception thrown when the game configuration is invalid.
 * <p>
 * This includes cases where game parameters do not satisfy business rules,
 * such as treasure count not being evenly divisible by player count.
 * </p>
 */
public class InvalidGameConfigurationException extends ApplicationException {

    /**
     * Constructs an InvalidGameConfigurationException with an error message.
     * @param message a description of the configuration error
     */
    public InvalidGameConfigurationException(String message) {
        super(message);
    }
}

