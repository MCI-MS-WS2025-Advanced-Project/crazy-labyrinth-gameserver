package mci.dibse.crazylabyrinth.gameserver.application.dto.message.command;

import java.util.List;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.CommandType;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.Direction;

/**
 * Command for pushing a tile into the board.
 * Immutable record implementing Command interface.
 */
public record PushTileCommand(
    int rowOrColIndex,
    Direction direction,
    List<Direction> tileEntrances
) implements Command {

    @Override
    public CommandType getType() {
        return CommandType.PUSH_TILE;
    }
}
