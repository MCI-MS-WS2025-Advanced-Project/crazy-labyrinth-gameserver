package mci.dibse.crazylabyrinth.gameserver.application.command;

/**
 * Application command for toggling AI control for a player.
 * This command includes the player ID and a flag indicating whether AI control is enabled or disabled.
 */
public record ToggleAICommand(
    String playerId,
    Boolean enabled
) implements Command {

    @Override
    public CommandType getType() {
        return CommandType.TOGGLE_AI;
    }
}
