package mci.dibse.crazylabyrinth.gameserver.message.command;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.model.enums.CommandType;

@Data
@EqualsAndHashCode(callSuper = true)
public class UseBeamCommand extends Command {
    private Coordinates targetCoordinates;

    public UseBeamCommand() {
        super(CommandType.USE_BEAM);
    }

    public UseBeamCommand(Coordinates targetCoordinates) {
        super(CommandType.USE_BEAM);
        this.targetCoordinates = targetCoordinates;
    }
}
