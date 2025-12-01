package mci.dibse.crazylabyrinth.gameserver.application.dto.message.command;

import java.util.List;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.CommandType;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.Direction;

/**
 * Command for using the Push Fixed bonus to push a normally fixed row/column.
 * Immutable record implementing Command interface.
 */
public record UsePushFixedCommand(
    int rowOrColIndex,
    Direction direction,
    List<Direction> tileEntrances
) implements Command {

    @Override
    public CommandType getType() {
        return CommandType.USE_PUSH_FIXED;
    }
}
