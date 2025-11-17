package mci.dibse.crazylabyrinth.gameserver.message.event;

import mci.dibse.crazylabyrinth.gameserver.model.enums.AchievementType;
import mci.dibse.crazylabyrinth.gameserver.model.enums.EventType;
import java.util.Objects;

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

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    public AchievementType getAchievement() {
        return achievement;
    }

    public void setAchievement(AchievementType achievement) {
        this.achievement = achievement;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        AchievementUnlockedEvent that = (AchievementUnlockedEvent) o;
        return Objects.equals(playerId, that.playerId) &&
               achievement == that.achievement;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), playerId, achievement);
    }

    @Override
    public String toString() {
        return "AchievementUnlockedEvent{" +
               "playerId='" + playerId + '\'' +
               ", achievement=" + achievement +
               ", type=" + getType() +
               '}';
    }
}

