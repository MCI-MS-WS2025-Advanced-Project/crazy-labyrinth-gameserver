package mci.dibse.crazylabyrinth.gameserver.application.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

/**
 * Command for toggling AI control for a player.
 * Matches API spec ToggleAICommandPayload.
 */
public record ToggleAICommand(
    @NotNull(message = "Enabled flag is required")
    Boolean enabled
) implements Command {

    @JsonCreator
    public ToggleAICommand(@JsonProperty("enabled") Boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public CommandType getType() {
        return CommandType.TOGGLE_AI;
    }
}
