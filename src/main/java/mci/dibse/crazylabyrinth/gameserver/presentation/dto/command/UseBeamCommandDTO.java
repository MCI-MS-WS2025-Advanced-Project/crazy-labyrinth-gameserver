package mci.dibse.crazylabyrinth.gameserver.presentation.dto.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.CommandTypeDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.CoordinatesDTO;

/**
 * WebSocket DTO for using the Beam bonus to teleport to any tile.
 * This DTO includes the target coordinates for the teleportation.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UseBeamCommandDTO(
    @NotNull(message = "Target coordinates cannot be null")
    @Valid
    CoordinatesDTO targetCoordinates
) implements CommandDTO {

    @JsonCreator
    public UseBeamCommandDTO(@JsonProperty("targetCoordinates") CoordinatesDTO targetCoordinates) {
        this.targetCoordinates = targetCoordinates;
    }

    @Override
    public CommandTypeDTO getType() {
        return CommandTypeDTO.USE_BEAM;
    }
}

