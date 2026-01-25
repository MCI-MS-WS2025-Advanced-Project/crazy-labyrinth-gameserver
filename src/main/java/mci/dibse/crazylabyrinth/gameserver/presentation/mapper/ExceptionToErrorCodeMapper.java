package mci.dibse.crazylabyrinth.gameserver.presentation.mapper;

import mci.dibse.crazylabyrinth.gameserver.application.exception.*;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.ErrorCodeDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Maps exceptions from application and domain layers to presentation layer error codes.
 * <p>
 * Following hexagonal architecture principles, this mapper serves as an adapter
 * in the presentation layer to translate internal exceptions to API-compliant error codes.
 * This ensures the API contract defined in the specification is maintained while
 * keeping internal exception details isolated from external clients.
 * </p>
 */
@Component
public class ExceptionToErrorCodeMapper {

    private static final Logger log = LoggerFactory.getLogger(ExceptionToErrorCodeMapper.class);

    /**
     * Maps an exception to the appropriate ErrorCodeDTO for the API response.
     * <p>
     * Supports mapping for:
     * - Domain exceptions (GameException and its subclasses)
     * - Application exceptions (ApplicationException and its subclasses)
     * - Presentation validation exceptions
     * - Generic exceptions (fallback to GENERAL)
     * </p>
     * @param exception the exception to map
     * @return the corresponding ErrorCodeDTO
     */
    public ErrorCodeDTO mapExceptionToErrorCode(Exception exception) {
        // Domain exceptions
        if (exception instanceof GameException.InvalidMoveException) {
            return ErrorCodeDTO.INVALID_MOVE;
        }
        if (exception instanceof GameException.NotYourTurnException) {
            return ErrorCodeDTO.NOT_YOUR_TURN;
        }
        if (exception instanceof GameException.InvalidPushException) {
            return ErrorCodeDTO.INVALID_PUSH;
        }
        if (exception instanceof GameException.BonusNotAvailableException) {
            return ErrorCodeDTO.BONUS_NOT_AVAILABLE;
        }

        // Application exceptions
        if (exception instanceof LobbyFullException) {
            return ErrorCodeDTO.LOBBY_FULL;
        }
        if (exception instanceof GameAlreadyStartedException) {
            return ErrorCodeDTO.GAME_ALREADY_STARTED;
        }
        if (exception instanceof NotAdminException) {
            return ErrorCodeDTO.NOT_ADMIN;
        }
        if (exception instanceof UsernameTakenException) {
            return ErrorCodeDTO.USERNAME_TAKEN;
        }
        if (exception instanceof PlayerNotFoundException) {
            return ErrorCodeDTO.PLAYER_NOT_FOUND;
        }
        if (exception instanceof PlayerNotConnectedException) {
            return ErrorCodeDTO.PLAYER_NOT_CONNECTED;
        }
        if (exception instanceof InvalidGameConfigurationException) {
            return ErrorCodeDTO.INVALID_COMMAND;
        }

        // Presentation layer exceptions
        if (exception instanceof ValidationException || exception instanceof IllegalArgumentException) {
            return ErrorCodeDTO.INVALID_COMMAND;
        }

        // Default fallback
        log.debug("Mapped exception {} to error code GENERAL", exception.getClass().getSimpleName());
        return ErrorCodeDTO.GENERAL;
    }
}

