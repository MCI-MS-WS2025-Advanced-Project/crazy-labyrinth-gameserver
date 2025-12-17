package mci.dibse.crazylabyrinth.gameserver.application.command;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;

/**
 * Application command for using the Beam bonus to teleport to any tile.
 * This command includes the player ID and target coordinates for the teleportation.
 */
public record UseBeamCommand(
    String playerId,
    Coordinates targetCoordinates
) implements Command {

    @Override
    public CommandType getType() {
        return CommandType.USE_BEAM;
    }
}
