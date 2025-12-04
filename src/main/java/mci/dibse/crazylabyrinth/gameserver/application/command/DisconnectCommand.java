package mci.dibse.crazylabyrinth.gameserver.application.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Represents a command for a player disconnecting from the game.
 * This command includes the player's username.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DisconnectCommand(
    @NotBlank(message = "Username cannot be blank")
    @Size(min = 1, max = 50, message = "Username must be between 1 and 50 characters")
    String username
) implements Command {

    /**
     * Constructs a DisconnectCommand with the specified username.
     *
     * @param username the username of the player
     */
    @JsonCreator
    public DisconnectCommand(@JsonProperty("username") String username) {
        this.username = username;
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
