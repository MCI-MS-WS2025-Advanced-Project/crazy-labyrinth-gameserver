package mci.dibse.crazylabyrinth.gameserver.application.dto.message.command;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.CommandType;

/**
 * Command for using the Beam bonus to teleport to any tile.
 * Immutable record implementing Command interface with validation constraints.
 * <p>
 * Addresses Issue #3.1: Missing Validation Layer
 * </p>
 */
public record UseBeamCommand(
    @NotNull(message = "Target coordinates cannot be null")
    @Valid
    Coordinates targetCoordinates
) implements Command {

    @Override
    public CommandType getType() {
        return CommandType.USE_BEAM;
    }
}
