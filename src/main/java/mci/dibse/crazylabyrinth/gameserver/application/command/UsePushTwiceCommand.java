package mci.dibse.crazylabyrinth.gameserver.application.command;

/**
 * Application command to use the Push Twice bonus, allowing a player to push again.
 * This command includes the player ID. The game state tracks push details.
 */
public record UsePushTwiceCommand(
    String playerId
) implements Command {

    @Override
    public CommandType getType() {
        return CommandType.USE_PUSH_TWICE;
    }
}
