package mci.dibse.crazylabyrinth.gameserver.application.validation;

import mci.dibse.crazylabyrinth.gameserver.application.dto.message.command.StartGameCommand;
import mci.dibse.crazylabyrinth.gameserver.application.exception.ApplicationException;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.ErrorCode;
import org.springframework.stereotype.Component;

/**
 * Validator for StartGameCommand.
 * Validates input parameters before they reach the domain layer.
 */
@Component
public class StartGameCommandValidator {

    private static final int MIN_BOARD_SIZE = 5;
    private static final int MAX_BOARD_SIZE = 15;
    private static final int MIN_TREASURE_COUNT = 1;
    private static final int MAX_TREASURE_COUNT = 50;
    private static final int MIN_BONUS_COUNT = 0;
    private static final int MAX_BONUS_COUNT = 20;
    private static final int MIN_GAME_DURATION = 60; // 1 minute
    private static final int MAX_GAME_DURATION = 7200; // 2 hours

    /**
     * Validates a StartGameCommand.
     * @param command the command to validate
     * @throws ApplicationException if validation fails
     */
    public void validate(StartGameCommand command) {
        if (command == null) {
            throw new ApplicationException(ErrorCode.GENERAL, "Start game command cannot be null");
        }

        if (command.getBoardSize() != null) {
            validateBoardSize(command.getBoardSize().rows(), command.getBoardSize().cols());
        }

        if (command.getTreasureCardCount() != null) {
            validateTreasureCount(command.getTreasureCardCount());
        }

        if (command.getTotalBonusCount() != null) {
            validateBonusCount(command.getTotalBonusCount());
        }

        if (command.getGameDurationInSeconds() != null) {
            validateGameDuration(command.getGameDurationInSeconds());
        }
    }

    private void validateBoardSize(int rows, int cols) {
        if (rows < MIN_BOARD_SIZE || rows > MAX_BOARD_SIZE) {
            throw new ApplicationException(
                ErrorCode.GENERAL,
                String.format("Board rows must be between %d and %d", MIN_BOARD_SIZE, MAX_BOARD_SIZE)
            );
        }
        if (cols < MIN_BOARD_SIZE || cols > MAX_BOARD_SIZE) {
            throw new ApplicationException(
                ErrorCode.GENERAL,
                String.format("Board columns must be between %d and %d", MIN_BOARD_SIZE, MAX_BOARD_SIZE)
            );
        }
        if (rows % 2 == 0 || cols % 2 == 0) {
            throw new ApplicationException(
                ErrorCode.GENERAL,
                "Board dimensions must be odd numbers"
            );
        }
    }

    private void validateTreasureCount(int count) {
        if (count < MIN_TREASURE_COUNT || count > MAX_TREASURE_COUNT) {
            throw new ApplicationException(
                ErrorCode.GENERAL,
                String.format("Treasure count must be between %d and %d", MIN_TREASURE_COUNT, MAX_TREASURE_COUNT)
            );
        }
    }

    private void validateBonusCount(int count) {
        if (count < MIN_BONUS_COUNT || count > MAX_BONUS_COUNT) {
            throw new ApplicationException(
                ErrorCode.GENERAL,
                String.format("Bonus count must be between %d and %d", MIN_BONUS_COUNT, MAX_BONUS_COUNT)
            );
        }
    }

    private void validateGameDuration(int seconds) {
        if (seconds < MIN_GAME_DURATION || seconds > MAX_GAME_DURATION) {
            throw new ApplicationException(
                ErrorCode.GENERAL,
                String.format("Game duration must be between %d and %d seconds", MIN_GAME_DURATION, MAX_GAME_DURATION)
            );
        }
    }
}

