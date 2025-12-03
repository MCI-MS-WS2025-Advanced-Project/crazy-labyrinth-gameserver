package mci.dibse.crazylabyrinth.gameserver.presentation.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.Direction;
import java.util.List;

/**
 * Tile on the game board.
 * Matches API spec Tile schema.
 * Note: API spec specifies that treasure and bonus cannot both be present.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TileDTO {
    private List<Direction> entrances;
    private TreasureDTO treasure;
    private BonusDTO bonus;

    @JsonProperty("isFixed")
    private boolean fixed;
}
