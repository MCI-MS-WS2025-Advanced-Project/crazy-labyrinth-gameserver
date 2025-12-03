package mci.dibse.crazylabyrinth.gameserver.application.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;

/**
 * Command for moving a player's pawn to a target position.
 * Matches API spec MovePawnCommandPayload.
 * <p>
 * Addresses Issue #3.1: Missing Validation Layer
 * </p>
 */
public record MovePawnCommand(
    @NotNull(message = "Target coordinates cannot be null")
    @Valid
    Coordinates targetCoordinates
) implements Command {

    @JsonCreator
    public MovePawnCommand(@JsonProperty("targetCoordinates") Coordinates targetCoordinates) {
        this.targetCoordinates = targetCoordinates;
    }

    @Override
    public CommandType getType() {
        return CommandType.MOVE_PAWN;
    }
}
