package mci.dibse.crazylabyrinth.gameserver.presentation.dto.model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.AchievementType;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.BonusType;
import java.util.ArrayList;
import java.util.List;

/**
 * Player state DTO for presentation layer.
 * Matches API spec PlayerState schema.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class PlayerStateDTO extends PlayerInfoDTO {
    private CoordinatesDTO currentPosition;
    private CoordinatesDTO homePosition;
    private List<TreasureDTO> treasuresFound = new ArrayList<>();
    private TreasureDTO currentTreasure;
    private int remainingTreasureCount;
    private List<AchievementType> achievements = new ArrayList<>();
    private List<BonusType> availableBonuses = new ArrayList<>();
}
