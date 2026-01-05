package mci.dibse.crazylabyrinth.gameserver.presentation.dto.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.CommandTypeDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.validation.SafeString;

/**
 * WebSocket DTO to use the Swap bonus, allowing a player to swap positions with another player.
 * This DTO requires the target player's ID to be specified.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UseSwapCommandDTO(
    @NotNull(message = "Target player ID is required")
    @SafeString(allowPunctuation = true, message = "Target player ID contains unsafe characters")
    String targetPlayerId
) implements CommandDTO {

    @JsonCreator
    public UseSwapCommandDTO(@JsonProperty("targetPlayerId") String targetPlayerId) {
        this.targetPlayerId = targetPlayerId;
    }

    @Override
    public CommandTypeDTO getType() {
        return CommandTypeDTO.USE_SWAP;
    }
}

