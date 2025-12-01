package mci.dibse.crazylabyrinth.gameserver.application.dto.message.command;

import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.CommandType;

/**
 * Command for using the Swap bonus to swap positions with another player.
 * Immutable record implementing Command interface.
 */
public record UseSwapCommand(
    String targetPlayerId
) implements Command {

    @Override
    public CommandType getType() {
        return CommandType.USE_SWAP;
    }
}
