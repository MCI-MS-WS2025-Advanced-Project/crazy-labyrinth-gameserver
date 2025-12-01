package mci.dibse.crazylabyrinth.gameserver.application.dto.message.command;

import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.CommandType;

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
