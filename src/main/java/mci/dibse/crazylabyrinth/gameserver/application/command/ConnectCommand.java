package mci.dibse.crazylabyrinth.gameserver.application.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Represents a command for a player connecting to the game.
 * This command includes the player's username and an optional identifier token for reconnection.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ConnectCommand(
    @NotBlank(message = "Username cannot be blank")
    @Size(min = 1, max = 50, message = "Username must be between 1 and 50 characters")
    String username,

    String identifierToken  // Optional: for reconnection to running games
) implements Command {

    /**
     * Constructs a ConnectCommand with the specified username.
     *
     * @param username the username of the player
     */
    public ConnectCommand(String username) {
        this(username, null);
    }

    /**
     * Constructs a ConnectCommand with the specified username and identifier token.
     *
     * @param username the username of the player
     * @param identifierToken the optional identifier token for reconnection
     */
    @JsonCreator
    public ConnectCommand(
            @JsonProperty("username") String username,
            @JsonProperty("identifierToken") String identifierToken) {
        this.username = username;
        this.identifierToken = identifierToken;
    }

    /**
     * Retrieves the type of this command.
     *
     * @return the command type, which is CommandType.CONNECT
     */
    @Override
    public CommandType getType() {
        return CommandType.CONNECT;
    }
}
