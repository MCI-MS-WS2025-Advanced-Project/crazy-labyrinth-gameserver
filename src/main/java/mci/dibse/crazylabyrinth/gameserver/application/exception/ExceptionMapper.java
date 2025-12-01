package mci.dibse.crazylabyrinth.gameserver.application.exception;

import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.ErrorCode;
import org.springframework.stereotype.Component;

/**
 * Maps domain exceptions to application exceptions.
 * This creates a clean boundary between domain and application layers,
 * preventing presentation layer from depending on domain exceptions.
 */
@Component
public class ExceptionMapper {

    /**
     * Maps a domain exception to an application exception with appropriate error code.
     * @param exception the domain exception
     * @return the mapped application exception
     */
    public ApplicationException mapDomainException(GameException exception) {
        return new ApplicationException(exception.getErrorCode(), exception.getMessage(), exception);
    }

    /**
     * Maps any throwable to an application exception.
     * Handles domain exceptions specially, treats others as general errors.
     * @param throwable the throwable to map
     * @return the mapped application exception
     */
    public ApplicationException mapToApplicationException(Throwable throwable) {
        if (throwable instanceof GameException gameException) {
            return mapDomainException(gameException);
        }

        if (throwable instanceof IllegalArgumentException) {
            return new ApplicationException(
                ErrorCode.GENERAL,
                throwable.getMessage(),
                throwable
            );
        }

        if (throwable instanceof IllegalStateException) {
            return new ApplicationException(
                ErrorCode.GENERAL,
                throwable.getMessage(),
                throwable
            );
        }

        return new ApplicationException(
            ErrorCode.GENERAL,
            "An unexpected error occurred",
            throwable
        );
    }
}

