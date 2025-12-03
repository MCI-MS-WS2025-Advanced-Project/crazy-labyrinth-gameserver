package mci.dibse.crazylabyrinth.gameserver.application.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Command for a player connecting to the game.
 * Matches API spec ConnectCommandPayload: username (minLength: 1, maxLength: 50).
 * Used by WebSocket and any future REST/GraphQL APIs.
 * <p>
 * Addresses Issue #3.1: Missing Validation Layer
 * </p>
 */
public record ConnectCommand(
    @NotBlank(message = "Username cannot be blank")
    @Size(min = 1, max = 50, message = "Username must be between 1 and 50 characters")
    String username,

    String playerId  // Optional: for reconnection
) implements Command {

    /**
     * Constructor for creating commands programmatically (tests, internal use).
     */
    public ConnectCommand(String username) {
        this(username, null);
    }

    /**
     * Constructor used by Jackson for JSON deserialization.
     */
    @JsonCreator
    public ConnectCommand(
            @JsonProperty("username") String username,
            @JsonProperty("playerId") String playerId) {
        this.username = username;
        this.playerId = playerId;
    }

    @Override
    public CommandType getType() {
        return CommandType.CONNECT;
    }
}
