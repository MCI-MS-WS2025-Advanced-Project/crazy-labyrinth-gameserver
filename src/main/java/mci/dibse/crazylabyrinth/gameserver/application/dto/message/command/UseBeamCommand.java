package mci.dibse.crazylabyrinth.gameserver.application.dto.message.command;

import mci.dibse.crazylabyrinth.gameserver.shared.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.CommandType;

/**
 * Command for using the Beam bonus to teleport to any tile.
 * Immutable record implementing Command interface.
 */
public record UseBeamCommand(
    Coordinates targetCoordinates
) implements Command {

    @Override
    public CommandType getType() {
        return CommandType.USE_BEAM;
    }
}
