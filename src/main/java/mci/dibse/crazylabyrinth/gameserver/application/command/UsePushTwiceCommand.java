package mci.dibse.crazylabyrinth.gameserver.application.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Represents a command to use the Push Twice bonus, allowing a player to push again.
 * This command does not require any parameters as the game state tracks push details.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UsePushTwiceCommand() implements Command {

    /**
     * Constructs a UsePushTwiceCommand.
     */
    @JsonCreator
    public UsePushTwiceCommand() {
    }

    /**
     * Retrieves the type of this command.
     *
     * @return the command type, which is CommandType.USE_PUSH_TWICE
     */
    @Override
    public CommandType getType() {
        return CommandType.USE_PUSH_TWICE;
    }
}
