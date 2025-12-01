package mci.dibse.crazylabyrinth.gameserver.application.dto.message.command;

import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.CommandType;

/**
 * Command for using the Push Twice bonus to push again.
 * Immutable record implementing Command interface (no parameters needed).
 */
public record UsePushTwiceCommand() implements Command {

    @Override
    public CommandType getType() {
        return CommandType.USE_PUSH_TWICE;
    }
}
