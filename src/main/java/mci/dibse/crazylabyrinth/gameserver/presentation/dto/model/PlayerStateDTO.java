package mci.dibse.crazylabyrinth.gameserver.presentation.dto.model;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.AchievementType;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;
import java.util.ArrayList;
import java.util.List;

/**
 * Player state DTO for presentation layer.
 * Matches API spec PlayerState schema.
 * Phase 4: Refactored from inheritance to composition for better design.
 * Uses @JsonUnwrapped to flatten PlayerInfo fields in JSON output.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlayerStateDTO {
    // Composition with PlayerInfo - @JsonUnwrapped flattens fields in JSON
    @JsonUnwrapped
    private PlayerInfoDTO playerInfo;

    // PlayerState-specific fields
    private CoordinatesDTO currentPosition;
    private CoordinatesDTO homePosition;
    private List<TreasureDTO> treasuresFound = new ArrayList<>();
    private TreasureDTO currentTreasure;
    private int remainingTreasureCount;
    private List<AchievementType> achievements = new ArrayList<>();
    private List<BonusType> availableBonuses = new ArrayList<>();
}
