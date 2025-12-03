package mci.dibse.crazylabyrinth.gameserver.presentation.dto.command;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.CoordinatesDTO;

/**
 * Command to move the pawn after pushing.
 * Matches API spec MovePawnCommandPayload.
 * Note: 'type' field is ignored as it's already extracted by the handler.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record MovePawnCommand(
    @NotNull
    @Valid
    CoordinatesDTO targetCoordinates
) {}

