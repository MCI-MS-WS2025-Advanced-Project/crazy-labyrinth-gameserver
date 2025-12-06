package mci.dibse.crazylabyrinth.gameserver.presentation.dto.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * WebSocket DTO for player disconnection commands.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DisconnectCommandDTO() implements CommandDTO {

    @JsonCreator
    public DisconnectCommandDTO() {
    }

    @Override
    public CommandTypeDTO getType() {
        return CommandTypeDTO.DISCONNECT;
    }
}

