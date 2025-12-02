package mci.dibse.crazylabyrinth.gameserver.application.dto.message.command;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.CommandType;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.Direction;

/**
 * Command for using the Push Fixed bonus to push a normally fixed row/column.
 * Immutable record implementing Command interface with validation constraints.
 * <p>
 * Addresses Issue #3.1: Missing Validation Layer
 * </p>
 */
public record UsePushFixedCommand(
    @Min(value = 0, message = "Row/column index must be non-negative")
    @Max(value = 6, message = "Row/column index must not exceed board size")
    int rowOrColIndex,

    @NotNull(message = "Direction cannot be null")
    Direction direction,

    @NotNull(message = "Tile entrances cannot be null")
    @NotEmpty(message = "Tile must have at least one entrance")
    @Size(min = 1, max = 4, message = "Tile can have 1-4 entrances")
    List<@NotNull Direction> tileEntrances
) implements Command {

    @Override
    public CommandType getType() {
        return CommandType.USE_PUSH_FIXED;
    }
}
