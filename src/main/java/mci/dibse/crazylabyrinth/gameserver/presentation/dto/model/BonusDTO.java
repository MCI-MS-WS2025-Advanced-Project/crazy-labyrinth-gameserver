package mci.dibse.crazylabyrinth.gameserver.presentation.dto.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.BonusType;

/**
 * Bonus item on a tile.
 * Matches API spec Bonus schema.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BonusDTO {
    private Integer id;
    private BonusType type;
}

