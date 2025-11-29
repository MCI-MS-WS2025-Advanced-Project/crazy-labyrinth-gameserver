package mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.command;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.CommandType;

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
