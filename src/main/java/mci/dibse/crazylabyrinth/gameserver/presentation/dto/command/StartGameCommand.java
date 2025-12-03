package mci.dibse.crazylabyrinth.gameserver.presentation.dto.command;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.BoardSizeDTO;

/**
 * Command to start the game with specific settings.
 * Matches API spec StartGameCommandPayload.
 * Note: 'type' field is ignored as it's already extracted by the handler.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record StartGameCommand(
    @NotNull
    @Valid
    BoardSizeDTO boardSize,

    @NotNull
    @Min(value = 2, message = "Must have at least 2 treasure cards")
    @Max(value = 24, message = "Cannot exceed 24 treasure cards")
    Integer treasureCardCount,

    @Min(value = 0, message = "Bonus count cannot be negative")
    Integer totalBonusCount,

    Integer gameDurationInSeconds
) {}

