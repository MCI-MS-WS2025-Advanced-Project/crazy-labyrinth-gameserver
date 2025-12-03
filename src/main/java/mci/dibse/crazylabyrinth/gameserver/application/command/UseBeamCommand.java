package mci.dibse.crazylabyrinth.gameserver.application.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;

/**
 * Command for using the Beam bonus to teleport to any tile.
 * Matches API spec UseBeamCommandPayload.
 * <p>
 * Addresses Issue #3.1: Missing Validation Layer
 * </p>
 */
public record UseBeamCommand(
    @NotNull(message = "Target coordinates cannot be null")
    @Valid
    Coordinates targetCoordinates
) implements Command {

    @JsonCreator
    public UseBeamCommand(@JsonProperty("targetCoordinates") Coordinates targetCoordinates) {
        this.targetCoordinates = targetCoordinates;
    }

    @Override
    public CommandType getType() {
        return CommandType.USE_BEAM;
    }
}
