package mci.dibse.crazylabyrinth.gameserver.application.dto.message.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.CommandType;

/**
 * Command for a player connecting to the game.
 * Immutable record implementing Command interface with validation constraints.
 * <p>
 * Addresses Issue #3.1: Missing Validation Layer
 * </p>
 */
public record ConnectCommand(
    @NotBlank(message = "Username cannot be blank")
    @Size(min = 2, max = 20, message = "Username must be between 2 and 20 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_-]+$", message = "Username can only contain letters, numbers, underscores and hyphens")
    String username,

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    String playerId
) implements Command {

    /**
     * Constructor for deserialization (username only).
     */
    public ConnectCommand(String username) {
        this(username, null);
    }

    @Override
    public CommandType getType() {
        return CommandType.CONNECT;
    }
}
