package mci.dibse.crazylabyrinth.gameserver.presentation.dto.command;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Command to push the extra tile into the board.
 * Matches API spec PushTileCommandPayload.
 * Note: 'type' field is ignored as it's already extracted by the handler.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PushTileCommand(
    @NotNull
    Integer rowOrColIndex,

    @NotNull
    String direction,

    @NotNull
    @NotEmpty
    @Size(min = 1, message = "Tile must have at least one entrance")
    List<String> tileEntrances
) {}

