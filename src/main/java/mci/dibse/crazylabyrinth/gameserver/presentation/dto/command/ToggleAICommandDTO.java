package mci.dibse.crazylabyrinth.gameserver.presentation.dto.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.CommandTypeDTO;

/**
 * WebSocket DTO for toggling AI control for a player.
 * This DTO includes a flag indicating whether AI control is enabled or disabled.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ToggleAICommandDTO(
    @NotNull(message = "Enabled flag is required")
    Boolean enabled
) implements CommandDTO {

    @JsonCreator
    public ToggleAICommandDTO(@JsonProperty("enabled") Boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public CommandTypeDTO getType() {
        return CommandTypeDTO.TOGGLE_AI;
    }
}

