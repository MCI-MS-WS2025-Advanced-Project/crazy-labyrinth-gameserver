package mci.dibse.crazylabyrinth.gameserver.message.command;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.model.enums.CommandType;

@Data
@EqualsAndHashCode(callSuper = true)
public class MovePawnCommand extends Command {
    private Coordinates targetCoordinates;

    public MovePawnCommand() {
        super(CommandType.MOVE_PAWN);
    }

    public MovePawnCommand(Coordinates targetCoordinates) {
        super(CommandType.MOVE_PAWN);
        this.targetCoordinates = targetCoordinates;
    }
}
