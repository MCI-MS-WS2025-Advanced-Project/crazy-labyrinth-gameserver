package mci.dibse.crazylabyrinth.gameserver.presentation.dto.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.CommandTypeDTO;

/**
 * WebSocket DTO to use the Push Twice bonus, allowing a player to push again.
 * This DTO does not require any parameters as the game state tracks push details.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UsePushTwiceCommandDTO() implements CommandDTO {

    @JsonCreator
    public UsePushTwiceCommandDTO() {
    }

    @Override
    public CommandTypeDTO getType() {
        return CommandTypeDTO.USE_PUSH_TWICE;
    }
}

