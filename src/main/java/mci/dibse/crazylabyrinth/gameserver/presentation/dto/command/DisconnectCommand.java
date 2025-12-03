package mci.dibse.crazylabyrinth.gameserver.presentation.dto.command;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Command to leave the game lobby.
 * Matches API spec DisconnectCommandPayload.
 * Note: 'type' field is ignored as it's already extracted by the handler.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DisconnectCommand(
    @NotBlank
    @Size(min = 1, max = 50, message = "Username must be between 1 and 50 characters")
    String username
) {}

