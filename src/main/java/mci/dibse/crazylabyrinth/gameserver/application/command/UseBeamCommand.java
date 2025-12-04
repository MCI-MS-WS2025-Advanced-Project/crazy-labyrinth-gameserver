package mci.dibse.crazylabyrinth.gameserver.application.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;

/**
 * Represents a command for using the Beam bonus to teleport to any tile.
 * This command includes the target coordinates for the teleportation.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UseBeamCommand(
    @NotNull(message = "Target coordinates cannot be null")
    @Valid
    Coordinates targetCoordinates
) implements Command {

    /**
     * Constructs a UseBeamCommand with the specified target coordinates.
     *
     * @param targetCoordinates the target coordinates for the teleportation
     */
    @JsonCreator
    public UseBeamCommand(@JsonProperty("targetCoordinates") Coordinates targetCoordinates) {
        this.targetCoordinates = targetCoordinates;
    }

    /**
     * Retrieves the type of this command.
     *
     * @return the command type, which is CommandType.USE_BEAM
     */
    @Override
    public CommandType getType() {
        return CommandType.USE_BEAM;
    }
}
