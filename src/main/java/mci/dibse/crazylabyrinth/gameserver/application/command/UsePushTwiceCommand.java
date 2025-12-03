package mci.dibse.crazylabyrinth.gameserver.application.command;

import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Command for using the Push Twice bonus to push again.
 * Matches API spec UsePushTwiceCommandPayload.
 * No parameters needed - the game state tracks push details.
 */
public record UsePushTwiceCommand() implements Command {

    @JsonCreator
    public UsePushTwiceCommand() {
    }

    @Override
    public CommandType getType() {
        return CommandType.USE_PUSH_TWICE;
    }
}
