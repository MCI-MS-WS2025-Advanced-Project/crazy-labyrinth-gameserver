package mci.dibse.crazylabyrinth.gameserver.model;

import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.model.enums.AchievementType;
import mci.dibse.crazylabyrinth.gameserver.model.enums.BonusType;

@EqualsAndHashCode(callSuper = true)
@Data
public class PlayerState extends PlayerInfo {
    private Coordinates currentPosition;
    private Coordinates homePosition;
    private List<Treasure> treasuresFound = new ArrayList<>();
    private Treasure currentTreasure;
    private int remainingTreasureCount;
    private List<Treasure> treasureDeck = new ArrayList<>();
    private List<AchievementType> achievements = new ArrayList<>();
    private List<BonusType> availableBonuses = new ArrayList<>();
}