package mci.dibse.crazylabyrinth.gameserver.application.command;

import java.util.List;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;

/**
 * Application command for pushing a tile into the board.
 * This command includes the player ID, row or column index, the direction of the push, and the tile entrances.
 */
public record PushTileCommand(
    String playerId,
    Integer rowOrColIndex,
    Direction direction,
    List<Direction> tileEntrances
) implements Command {

    @Override
    public CommandType getType() {
        return CommandType.PUSH_TILE;
    }
}
