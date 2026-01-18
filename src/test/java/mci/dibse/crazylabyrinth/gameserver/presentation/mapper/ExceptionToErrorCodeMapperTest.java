package mci.dibse.crazylabyrinth.gameserver.presentation.mapper;

import static org.junit.jupiter.api.Assertions.*;

import mci.dibse.crazylabyrinth.gameserver.application.exception.*;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.ErrorCodeDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for ExceptionToErrorCodeMapper
 * Verifies correct mapping from exceptions to error codes
 * Maps to test cases: UT-ERROR-MAPPER-01 through UT-ERROR-MAPPER-15
 */
@DisplayName("ExceptionToErrorCodeMapper Tests")
class ExceptionToErrorCodeMapperTest {

    private ExceptionToErrorCodeMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new ExceptionToErrorCodeMapper();
    }

    @Nested
    @DisplayName("Domain Exception Mapping")
    class DomainExceptionMapping {

        /**
         * UT-ERROR-MAPPER-01: Maps InvalidMoveException to INVALID_MOVE
         */
        @Test
        @DisplayName("UT-ERROR-MAPPER-01: Maps InvalidMoveException correctly")
        void testMapInvalidMoveException() {
            // GIVEN: InvalidMoveException
            Exception exception = new GameException.InvalidMoveException("Invalid move");

            // WHEN: Mapping exception to error code
            ErrorCodeDTO errorCode = mapper.mapExceptionToErrorCode(exception);

            // THEN: Error code is INVALID_MOVE
            assertEquals(ErrorCodeDTO.INVALID_MOVE, errorCode);
        }

        /**
         * UT-ERROR-MAPPER-02: Maps NotYourTurnException to NOT_YOUR_TURN
         */
        @Test
        @DisplayName("UT-ERROR-MAPPER-02: Maps NotYourTurnException correctly")
        void testMapNotYourTurnException() {
            // GIVEN: NotYourTurnException
            Exception exception = new GameException.NotYourTurnException("Not your turn");

            // WHEN: Mapping exception to error code
            ErrorCodeDTO errorCode = mapper.mapExceptionToErrorCode(exception);

            // THEN: Error code is NOT_YOUR_TURN
            assertEquals(ErrorCodeDTO.NOT_YOUR_TURN, errorCode);
        }

        /**
         * UT-ERROR-MAPPER-03: Maps InvalidPushException to INVALID_PUSH
         */
        @Test
        @DisplayName("UT-ERROR-MAPPER-03: Maps InvalidPushException correctly")
        void testMapInvalidPushException() {
            // GIVEN: InvalidPushException
            Exception exception = new GameException.InvalidPushException("Invalid push");

            // WHEN: Mapping exception to error code
            ErrorCodeDTO errorCode = mapper.mapExceptionToErrorCode(exception);

            // THEN: Error code is INVALID_PUSH
            assertEquals(ErrorCodeDTO.INVALID_PUSH, errorCode);
        }

        /**
         * UT-ERROR-MAPPER-04: Maps BonusNotAvailableException to BONUS_NOT_AVAILABLE
         */
        @Test
        @DisplayName("UT-ERROR-MAPPER-04: Maps BonusNotAvailableException correctly")
        void testMapBonusNotAvailableException() {
            // GIVEN: BonusNotAvailableException
            Exception exception = new GameException.BonusNotAvailableException("Bonus not available");

            // WHEN: Mapping exception to error code
            ErrorCodeDTO errorCode = mapper.mapExceptionToErrorCode(exception);

            // THEN: Error code is BONUS_NOT_AVAILABLE
            assertEquals(ErrorCodeDTO.BONUS_NOT_AVAILABLE, errorCode);
        }
    }

    @Nested
    @DisplayName("Application Exception Mapping")
    class ApplicationExceptionMapping {

        /**
         * UT-ERROR-MAPPER-05: Maps LobbyFullException to LOBBY_FULL
         */
        @Test
        @DisplayName("UT-ERROR-MAPPER-05: Maps LobbyFullException correctly")
        void testMapLobbyFullException() {
            // GIVEN: LobbyFullException
            Exception exception = new LobbyFullException("Lobby is full");

            // WHEN: Mapping exception to error code
            ErrorCodeDTO errorCode = mapper.mapExceptionToErrorCode(exception);

            // THEN: Error code is LOBBY_FULL
            assertEquals(ErrorCodeDTO.LOBBY_FULL, errorCode);
        }

        /**
         * UT-ERROR-MAPPER-06: Maps GameAlreadyStartedException to GAME_ALREADY_STARTED
         */
        @Test
        @DisplayName("UT-ERROR-MAPPER-06: Maps GameAlreadyStartedException correctly")
        void testMapGameAlreadyStartedException() {
            // GIVEN: GameAlreadyStartedException
            Exception exception = new GameAlreadyStartedException("Game already started");

            // WHEN: Mapping exception to error code
            ErrorCodeDTO errorCode = mapper.mapExceptionToErrorCode(exception);

            // THEN: Error code is GAME_ALREADY_STARTED
            assertEquals(ErrorCodeDTO.GAME_ALREADY_STARTED, errorCode);
        }

        /**
         * UT-ERROR-MAPPER-07: Maps NotAdminException to NOT_ADMIN
         */
        @Test
        @DisplayName("UT-ERROR-MAPPER-07: Maps NotAdminException correctly")
        void testMapNotAdminException() {
            // GIVEN: NotAdminException
            Exception exception = new NotAdminException("Not admin");

            // WHEN: Mapping exception to error code
            ErrorCodeDTO errorCode = mapper.mapExceptionToErrorCode(exception);

            // THEN: Error code is NOT_ADMIN
            assertEquals(ErrorCodeDTO.NOT_ADMIN, errorCode);
        }

        /**
         * UT-ERROR-MAPPER-08: Maps UsernameTakenException to USERNAME_TAKEN
         */
        @Test
        @DisplayName("UT-ERROR-MAPPER-08: Maps UsernameTakenException correctly")
        void testMapUsernameTakenException() {
            // GIVEN: UsernameTakenException
            Exception exception = new UsernameTakenException("Username taken");

            // WHEN: Mapping exception to error code
            ErrorCodeDTO errorCode = mapper.mapExceptionToErrorCode(exception);

            // THEN: Error code is USERNAME_TAKEN
            assertEquals(ErrorCodeDTO.USERNAME_TAKEN, errorCode);
        }

        /**
         * UT-ERROR-MAPPER-09: Maps PlayerNotFoundException to PLAYER_NOT_FOUND
         */
        @Test
        @DisplayName("UT-ERROR-MAPPER-09: Maps PlayerNotFoundException correctly")
        void testMapPlayerNotFoundException() {
            // GIVEN: PlayerNotFoundException
            Exception exception = new PlayerNotFoundException("Player not found");

            // WHEN: Mapping exception to error code
            ErrorCodeDTO errorCode = mapper.mapExceptionToErrorCode(exception);

            // THEN: Error code is PLAYER_NOT_FOUND
            assertEquals(ErrorCodeDTO.PLAYER_NOT_FOUND, errorCode);
        }

        /**
         * UT-ERROR-MAPPER-10: Maps PlayerNotConnectedException to PLAYER_NOT_CONNECTED
         */
        @Test
        @DisplayName("UT-ERROR-MAPPER-10: Maps PlayerNotConnectedException correctly")
        void testMapPlayerNotConnectedException() {
            // GIVEN: PlayerNotConnectedException
            Exception exception = new PlayerNotConnectedException("Player not connected");

            // WHEN: Mapping exception to error code
            ErrorCodeDTO errorCode = mapper.mapExceptionToErrorCode(exception);

            // THEN: Error code is PLAYER_NOT_CONNECTED
            assertEquals(ErrorCodeDTO.PLAYER_NOT_CONNECTED, errorCode);
        }

        /**
         * UT-ERROR-MAPPER-11: Maps InvalidGameConfigurationException to INVALID_COMMAND
         */
        @Test
        @DisplayName("UT-ERROR-MAPPER-11: Maps InvalidGameConfigurationException correctly")
        void testMapInvalidGameConfigurationException() {
            // GIVEN: InvalidGameConfigurationException
            Exception exception = new InvalidGameConfigurationException("Invalid configuration");

            // WHEN: Mapping exception to error code
            ErrorCodeDTO errorCode = mapper.mapExceptionToErrorCode(exception);

            // THEN: Error code is INVALID_COMMAND
            assertEquals(ErrorCodeDTO.INVALID_COMMAND, errorCode);
        }
    }

    @Nested
    @DisplayName("Presentation Exception Mapping")
    class PresentationExceptionMapping {

        /**
         * UT-ERROR-MAPPER-12: Maps ValidationException to INVALID_COMMAND
         */
        @Test
        @DisplayName("UT-ERROR-MAPPER-12: Maps ValidationException correctly")
        void testMapValidationException() {
            // GIVEN: ValidationException
            Exception exception = new ValidationException("Validation failed");

            // WHEN: Mapping exception to error code
            ErrorCodeDTO errorCode = mapper.mapExceptionToErrorCode(exception);

            // THEN: Error code is INVALID_COMMAND
            assertEquals(ErrorCodeDTO.INVALID_COMMAND, errorCode);
        }

        /**
         * UT-ERROR-MAPPER-13: Maps IllegalArgumentException to INVALID_COMMAND
         */
        @Test
        @DisplayName("UT-ERROR-MAPPER-13: Maps IllegalArgumentException correctly")
        void testMapIllegalArgumentException() {
            // GIVEN: IllegalArgumentException
            Exception exception = new IllegalArgumentException("Illegal argument");

            // WHEN: Mapping exception to error code
            ErrorCodeDTO errorCode = mapper.mapExceptionToErrorCode(exception);

            // THEN: Error code is INVALID_COMMAND
            assertEquals(ErrorCodeDTO.INVALID_COMMAND, errorCode);
        }
    }

    @Nested
    @DisplayName("Fallback Mapping")
    class FallbackMapping {

        /**
         * UT-ERROR-MAPPER-14: Maps unknown exception to GENERAL
         */
        @Test
        @DisplayName("UT-ERROR-MAPPER-14: Maps unknown exception to GENERAL")
        void testMapUnknownException() {
            // GIVEN: Unknown exception type
            Exception exception = new RuntimeException("Unknown error");

            // WHEN: Mapping exception to error code
            ErrorCodeDTO errorCode = mapper.mapExceptionToErrorCode(exception);

            // THEN: Error code is GENERAL
            assertEquals(ErrorCodeDTO.GENERAL, errorCode);
        }

        /**
         * UT-ERROR-MAPPER-15: Maps generic GameException to GENERAL
         */
        @Test
        @DisplayName("UT-ERROR-MAPPER-15: Maps generic GameException to GENERAL")
        void testMapGenericGameException() {
            // GIVEN: Generic GameException (not a specific subclass)
            Exception exception = new GameException.GeneralGameException("General game error");

            // WHEN: Mapping exception to error code
            ErrorCodeDTO errorCode = mapper.mapExceptionToErrorCode(exception);

            // THEN: Error code is GENERAL (fallback for unmapped exceptions)
            assertEquals(ErrorCodeDTO.GENERAL, errorCode);
        }

        /**
         * UT-ERROR-MAPPER-16: Maps NullPointerException to GENERAL
         */
        @Test
        @DisplayName("UT-ERROR-MAPPER-16: Maps NullPointerException to GENERAL")
        void testMapNullPointerException() {
            // GIVEN: NullPointerException
            Exception exception = new NullPointerException("Null pointer");

            // WHEN: Mapping exception to error code
            ErrorCodeDTO errorCode = mapper.mapExceptionToErrorCode(exception);

            // THEN: Error code is GENERAL
            assertEquals(ErrorCodeDTO.GENERAL, errorCode);
        }

        /**
         * Verifies that generic ApplicationException maps to GENERAL
         */
        @Test
        @DisplayName("Maps generic ApplicationException to GENERAL")
        void testMapGenericApplicationException() {
            // GIVEN: Generic ApplicationException (not a specific subclass)
            Exception exception = new ApplicationException("Application error");

            // WHEN: Mapping exception to error code
            ErrorCodeDTO errorCode = mapper.mapExceptionToErrorCode(exception);

            // THEN: Error code is GENERAL (fallback for unmapped exceptions)
            assertEquals(ErrorCodeDTO.GENERAL, errorCode);
        }
    }
}
