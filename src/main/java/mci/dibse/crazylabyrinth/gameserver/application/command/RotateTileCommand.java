package mci.dibse.crazylabyrinth.gameserver.application.command;

public record RotateTileCommand(
        String playerId
) implements Command {

    @Override
    public CommandType getType() {
        return CommandType.ROTATE_TILE;
    }
}