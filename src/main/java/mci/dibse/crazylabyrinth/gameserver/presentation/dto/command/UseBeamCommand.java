package mci.dibse.crazylabyrinth.gameserver.presentation.dto.command;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.CoordinatesDTO;

/**
 * Bonus command to teleport to target.
 * Matches API spec UseBeamCommandPayload.
 * Note: 'type' field is ignored as it's already extracted by the handler.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UseBeamCommand(
    @NotNull
    @Valid
    CoordinatesDTO targetCoordinates
) {}

