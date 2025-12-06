package mci.dibse.crazylabyrinth.gameserver.application.command;

/**
 * Application command for a player connecting to the game.
 * This command includes the player's username and an optional identifier token for reconnection.
 */
public record ConnectCommand(
    String username,
    String identifierToken  // Optional: for reconnection to running games
) implements Command {

    @Override
    public CommandType getType() {
        return CommandType.CONNECT;
    }
}
