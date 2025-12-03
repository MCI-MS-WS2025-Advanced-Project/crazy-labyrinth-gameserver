package mci.dibse.crazylabyrinth.gameserver.application.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.AchievementType;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.PlayerColor;

import java.util.ArrayList;
import java.util.List;

/**
 * Player state application model.
 * Phase 4: Refactored from inheritance to composition for better design.
 * Now uses composition with PlayerInfo instead of extending it.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GamePlayer {
    // PlayerInfo fields (composition pattern - flat structure for simplicity)
    private String id;
    private String name;
    private PlayerColor color;
    private boolean admin;
    private boolean ready;
    private boolean aiControlled;

    // PlayerState-specific fields
    private Coordinates currentPosition;
    private Coordinates homePosition;
    private List<Treasure> treasuresFound = new ArrayList<>();
    private Treasure currentTreasure;
    private int remainingTreasureCount;
    private List<AchievementType> achievements = new ArrayList<>();
    private List<BonusType> availableBonuses = new ArrayList<>();
}