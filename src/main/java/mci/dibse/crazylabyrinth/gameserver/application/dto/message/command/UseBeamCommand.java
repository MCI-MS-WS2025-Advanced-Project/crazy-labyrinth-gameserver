package mci.dibse.crazylabyrinth.gameserver.application.dto.message.command;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.shared.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.CommandType;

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
