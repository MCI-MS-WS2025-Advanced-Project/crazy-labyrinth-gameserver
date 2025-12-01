package mci.dibse.crazylabyrinth.gameserver.application.dto.message.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.CommandType;

/**
 * Command for a player connecting to the game.
 * Immutable record implementing Command interface.
 */
public record ConnectCommand(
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
