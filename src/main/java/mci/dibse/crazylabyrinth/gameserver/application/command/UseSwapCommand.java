package mci.dibse.crazylabyrinth.gameserver.application.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

/**
 * Represents a command to use the Swap bonus, allowing a player to swap positions with another player.
 * This command requires the target player's ID to be specified.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UseSwapCommand(
    @NotNull(message = "Target player ID is required")
    String targetPlayerId
) implements Command {

    /**
     * Constructs a UseSwapCommand with the specified target player ID.
     *
     * @param targetPlayerId the ID of the target player to swap positions with
     */
    @JsonCreator
    public UseSwapCommand(@JsonProperty("targetPlayerId") String targetPlayerId) {
        this.targetPlayerId = targetPlayerId;
    }

    /**
     * Retrieves the type of this command.
     *
     * @return the command type, which is CommandType.USE_SWAP
     */
    @Override
    public CommandType getType() {
        return CommandType.USE_SWAP;
    }
}
