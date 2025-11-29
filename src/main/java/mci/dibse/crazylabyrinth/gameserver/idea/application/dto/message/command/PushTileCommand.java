package mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.command;

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.CommandType;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.Direction;

@Data
@EqualsAndHashCode(callSuper = true)
public class PushTileCommand extends Command {
    private int rowOrColIndex;
    private Direction direction;
    private List<Direction> tileEntrances;

    public PushTileCommand() {
        super(CommandType.PUSH_TILE);
    }

    public PushTileCommand(int rowOrColIndex, Direction direction, List<Direction> tileEntrances) {
        super(CommandType.PUSH_TILE);
        this.rowOrColIndex = rowOrColIndex;
        this.direction = direction;
        this.tileEntrances = tileEntrances;
    }
}
