package mci.dibse.crazylabyrinth.gameserver.presentation.dto.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.CommandTypeDTO;

/**
 * WebSocket DTO to represent a rotate tile command from the client.
 * This DTO does not contain any additional data beyond the command type.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record RotateTileCommandDTO() implements CommandDTO {

    @JsonCreator
    public RotateTileCommandDTO() {
    }

    @Override
    public CommandTypeDTO getType() {
        return CommandTypeDTO.ROTATE_TILE;
    }
}

