package mci.dibse.crazylabyrinth.gameserver.application.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

/**
 * Command for using the Swap bonus to swap positions with another player.
 * Matches API spec UseSwapCommandPayload.
 * <p>
 * Addresses Issue #3.1: Missing Validation Layer
 * </p>
 */
public record UseSwapCommand(
    @NotNull(message = "Target player ID is required")
    String targetPlayerId
) implements Command {

    @JsonCreator
    public UseSwapCommand(@JsonProperty("targetPlayerId") String targetPlayerId) {
        this.targetPlayerId = targetPlayerId;
    }

    @Override
    public CommandType getType() {
        return CommandType.USE_SWAP;
    }
}
