package mci.dibse.crazylabyrinth.gameserver.message.event;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.model.enums.AchievementType;
import mci.dibse.crazylabyrinth.gameserver.model.enums.EventType;

@Data
@EqualsAndHashCode(callSuper = true)
public class AchievementUnlockedEvent extends Event {
    private String playerId;
    private AchievementType achievement;

    public AchievementUnlockedEvent() {
        super(null);
    }

    public AchievementUnlockedEvent(String playerId, AchievementType achievement) {
        super(EventType.ACHIEVEMENT_UNLOCKED);
        this.playerId = playerId;
        this.achievement = achievement;
    }
}
