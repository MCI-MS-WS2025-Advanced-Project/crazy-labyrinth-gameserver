package mci.dibse.crazylabyrinth.gameserver.presentation.dto.command;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;

/**
 * Command to enable/disable AI bot for this player.
 * Matches API spec ToggleAICommandPayload.
 * Note: 'type' field is ignored as it's already extracted by the handler.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ToggleAICommand(
    @NotNull
    Boolean enabled
) {}

