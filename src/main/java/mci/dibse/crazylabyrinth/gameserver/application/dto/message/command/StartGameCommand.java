package mci.dibse.crazylabyrinth.gameserver.application.dto.message.command;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.BoardSize;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.CommandType;

/**
 * Command for starting a game with specified configuration.
 * Immutable record implementing Command interface with validation constraints.
 * <p>
 * Addresses Issue #3.1: Missing Validation Layer
 * </p>
 */
public record StartGameCommand(
    BoardSize boardSize,

    @Min(value = 1, message = "Must have at least 1 treasure card")
    @Max(value = 50, message = "Cannot exceed 50 treasure cards")
    Integer treasureCardCount,

    @Min(value = 0, message = "Bonus count cannot be negative")
    @Max(value = 20, message = "Cannot exceed 20 bonuses")
    Integer totalBonusCount,

    @Positive(message = "Game duration must be positive")
    @Max(value = 7200, message = "Game duration cannot exceed 2 hours (7200 seconds)")
    Integer gameDurationInSeconds
) implements Command {

    @Override
    public CommandType getType() {
        return CommandType.START_GAME;
    }
}
