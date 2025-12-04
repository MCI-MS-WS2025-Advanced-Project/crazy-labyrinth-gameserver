package mci.dibse.crazylabyrinth.gameserver.application.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Represents a command for a player connecting to the game.
 * This command includes the player's username and an optional player ID for reconnection.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ConnectCommand(
    @NotBlank(message = "Username cannot be blank")
    @Size(min = 1, max = 50, message = "Username must be between 1 and 50 characters")
    String username,

    String playerId  // Optional: for reconnection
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
     * Constructs a ConnectCommand with the specified username and player ID.
     *
     * @param username the username of the player
     * @param playerId the optional player ID for reconnection
     */
    @JsonCreator
    public ConnectCommand(
            @JsonProperty("username") String username,
            @JsonProperty("playerId") String playerId) {
        this.username = username;
        this.playerId = playerId;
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
