package mci.dibse.crazylabyrinth.gameserver.application.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Represents a command for a player disconnecting from the game.
 * This command includes the player's username.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DisconnectCommand(
) implements Command {

    /**
     * Constructs a DisconnectCommand
     */
    @JsonCreator
    public DisconnectCommand() {
    }

    /**
     * Retrieves the type of this command.
     *
     * @return the command type, which is CommandType.DISCONNECT
     */
    @Override
    public CommandType getType() {
        return CommandType.DISCONNECT;
    }
}
