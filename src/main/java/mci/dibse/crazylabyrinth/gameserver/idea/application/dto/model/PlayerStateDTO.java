package mci.dibse.crazylabyrinth.gameserver.idea.application.dto.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.PlayerInfo;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.AchievementType;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.BonusType;

import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class PlayerStateDTO extends PlayerInfo {
    private Coordinates currentPosition;
    private Coordinates homePosition;
    private List<Treasure> treasuresFound = new ArrayList<>();
    private Treasure currentTreasure;
    private int remainingTreasureCount;
    private List<Treasure> treasureDeck = new ArrayList<>();
    private List<AchievementType> achievements = new ArrayList<>();
    private List<BonusType> availableBonuses = new ArrayList<>();
}