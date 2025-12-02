package mci.dibse.crazylabyrinth.gameserver.application.dto.message.command;

import jakarta.validation.constraints.NotBlank;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.CommandType;

/**
 * Command for using the Swap bonus to swap positions with another player.
 * Immutable record implementing Command interface with validation constraints.
 * <p>
 * Addresses Issue #3.1: Missing Validation Layer
 * </p>
 */
public record UseSwapCommand(
    @NotBlank(message = "Target player ID cannot be blank")
    String targetPlayerId
) implements Command {

    @Override
    public CommandType getType() {
        return CommandType.USE_SWAP;
    }
}
