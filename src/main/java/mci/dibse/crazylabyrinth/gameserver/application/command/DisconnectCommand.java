package mci.dibse.crazylabyrinth.gameserver.application.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Command for a player disconnecting from the game.
 * Matches API spec DisconnectCommandPayload: username (minLength: 1, maxLength: 50).
 */
public record DisconnectCommand(
    @NotBlank(message = "Username cannot be blank")
    @Size(min = 1, max = 50, message = "Username must be between 1 and 50 characters")
    String username
) implements Command {

    @JsonCreator
    public DisconnectCommand(@JsonProperty("username") String username) {
        this.username = username;
    }

    @Override
    public CommandType getType() {
        return CommandType.DISCONNECT;
    }
}
