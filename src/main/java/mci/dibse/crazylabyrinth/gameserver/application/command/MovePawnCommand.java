package mci.dibse.crazylabyrinth.gameserver.application.command;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;

/**
 * Application command for moving a player's pawn to a target position.
 * This command includes the player ID and target coordinates for the move.
 */
public record MovePawnCommand(
    String playerId,
    Coordinates targetCoordinates
) implements Command {

    @Override
    public CommandType getType() {
        return CommandType.MOVE_PAWN;
    }
}
