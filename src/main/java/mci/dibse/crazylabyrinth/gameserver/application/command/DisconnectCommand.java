package mci.dibse.crazylabyrinth.gameserver.application.command;


/**
 * Command for a player disconnecting from the game.
 * Immutable record implementing Command interface.
 */
public record DisconnectCommand(
    String username
) implements Command {

    @Override
    public CommandType getType() {
        return CommandType.DISCONNECT;
    }
}
