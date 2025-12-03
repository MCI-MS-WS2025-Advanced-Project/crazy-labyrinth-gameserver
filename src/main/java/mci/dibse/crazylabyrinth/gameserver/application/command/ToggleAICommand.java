package mci.dibse.crazylabyrinth.gameserver.application.command;

import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.CommandType;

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
