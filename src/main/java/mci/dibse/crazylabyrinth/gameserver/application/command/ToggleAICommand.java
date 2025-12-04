package mci.dibse.crazylabyrinth.gameserver.application.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

/**
 * Represents a command for toggling AI control for a player.
 * This command includes a flag indicating whether AI control is enabled or disabled.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ToggleAICommand(
    @NotNull(message = "Enabled flag is required")
    Boolean enabled
) implements Command {

    /**
     * Constructs a ToggleAICommand with the specified enabled flag.
     *
     * @param enabled true to enable AI control, false to disable
     */
    @JsonCreator
    public ToggleAICommand(@JsonProperty("enabled") Boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * Retrieves the type of this command.
     *
     * @return the command type, which is CommandType.TOGGLE_AI
     */
    @Override
    public CommandType getType() {
        return CommandType.TOGGLE_AI;
    }
}
