package mci.dibse.crazylabyrinth.gameserver.application.command;


/**
 * Command for toggling AI control for a player.
 * Immutable record implementing Command interface.
 */
public record ToggleAICommand(
    boolean enabled
) implements Command {

    @Override
    public CommandType getType() {
        return CommandType.TOGGLE_AI;
    }
}
