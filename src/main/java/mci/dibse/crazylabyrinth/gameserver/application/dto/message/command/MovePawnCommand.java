package mci.dibse.crazylabyrinth.gameserver.application.dto.message.command;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.CommandType;

/**
 * Command for moving a player's pawn to a target position.
 * Immutable record implementing Command interface with validation constraints.
 * <p>
 * Addresses Issue #3.1: Missing Validation Layer
 * </p>
 */
public record MovePawnCommand(
    @NotNull(message = "Target coordinates cannot be null")
    @Valid
    Coordinates targetCoordinates
) implements Command {

    @Override
    public CommandType getType() {
        return CommandType.MOVE_PAWN;
    }
}
