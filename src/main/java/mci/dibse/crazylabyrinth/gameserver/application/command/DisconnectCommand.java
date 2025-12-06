package mci.dibse.crazylabyrinth.gameserver.application.command;

/**
 * Application command for a player disconnecting from the game.
 * This command includes the player ID of the disconnecting player.
 */
public record DisconnectCommand(
    String playerId
) implements Command {

    @Override
    public CommandType getType() {
        return CommandType.DISCONNECT;
    }
}
