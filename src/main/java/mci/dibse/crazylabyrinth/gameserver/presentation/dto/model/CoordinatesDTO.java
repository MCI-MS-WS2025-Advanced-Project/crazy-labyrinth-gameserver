package mci.dibse.crazylabyrinth.gameserver.presentation.dto.model;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Coordinates on the game board.
 * Matches API spec Coordinates schema.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CoordinatesDTO {
    @NotNull
    private Integer x;

    @NotNull
    private Integer y;
}
