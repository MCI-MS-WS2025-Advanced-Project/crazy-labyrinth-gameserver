package mci.dibse.crazylabyrinth.gameserver.presentation.dto.command;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Bonus command to move a normally fixed tile.
 * Matches API spec UsePushFixedCommandPayload.
 * Note: 'type' field is ignored as it's already extracted by the handler.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UsePushFixedCommand(
    @NotNull
    Integer rowOrColIndex,

    @NotNull
    String direction,

    @NotNull
    @NotEmpty
    List<String> tileEntrances
) {}

