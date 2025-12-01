package mci.dibse.crazylabyrinth.gameserver.application.dto.message.command;

import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.CommandType;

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
