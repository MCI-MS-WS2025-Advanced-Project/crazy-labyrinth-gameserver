package mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.command;

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.CommandType;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.Direction;

@Data
@EqualsAndHashCode(callSuper = true)
public class UsePushFixedCommand extends Command {
    private int rowOrColIndex;
    private Direction direction;
    private List<Direction> tileEntrances;

    public UsePushFixedCommand() {
        super(CommandType.USE_PUSH_FIXED);
    }

    public UsePushFixedCommand(
            int rowOrColIndex, Direction direction, List<Direction> tileEntrances) {
        super(CommandType.USE_PUSH_FIXED);
        this.rowOrColIndex = rowOrColIndex;
        this.direction = direction;
        this.tileEntrances = tileEntrances;
    }
}
