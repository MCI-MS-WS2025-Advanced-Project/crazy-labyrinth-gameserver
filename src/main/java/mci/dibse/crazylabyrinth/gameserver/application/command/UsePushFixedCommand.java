package mci.dibse.crazylabyrinth.gameserver.application.command;

import java.util.List;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;

/**
 * Application command for using the Push Fixed bonus to push a normally fixed row or column.
 * This command includes the player ID, row or column index, the direction of the push, and the tile entrances.
 */
public record UsePushFixedCommand(
    String playerId,
    Integer rowOrColIndex,
    Direction direction,
    List<Direction> tileEntrances
) implements Command {

    @Override
    public CommandType getType() {
        return CommandType.USE_PUSH_FIXED;
    }
}
