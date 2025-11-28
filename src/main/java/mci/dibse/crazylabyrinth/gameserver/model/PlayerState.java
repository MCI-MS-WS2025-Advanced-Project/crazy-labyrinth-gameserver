package mci.dibse.crazylabyrinth.gameserver.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import mci.dibse.crazylabyrinth.gameserver.model.enums.AchievementType;
import mci.dibse.crazylabyrinth.gameserver.model.enums.BonusType;

public class PlayerState extends PlayerInfo {
    private Coordinates currentPosition;
    private Coordinates homePosition;
    private List<Treasure> treasuresFound = new ArrayList<>();
    private Treasure currentTreasure;
    private int remainingTreasureCount;
    private List<Treasure> treasureDeck = new ArrayList<>();
    private List<AchievementType> achievements = new ArrayList<>();
    private List<BonusType> availableBonuses = new ArrayList<>();

    public PlayerState() {
    }

    public Coordinates getCurrentPosition() {
        return currentPosition;
    }

    public void setCurrentPosition(Coordinates currentPosition) {
        this.currentPosition = currentPosition;
    }

    public Coordinates getHomePosition() {
        return homePosition;
    }

    public void setHomePosition(Coordinates homePosition) {
        this.homePosition = homePosition;
    }

    public List<Treasure> getTreasuresFound() {
        return treasuresFound;
    }

    public void setTreasuresFound(List<Treasure> treasuresFound) {
        this.treasuresFound = treasuresFound;
    }

    public Treasure getCurrentTreasure() {
        return currentTreasure;
    }

    public void setCurrentTreasure(Treasure currentTreasure) {
        this.currentTreasure = currentTreasure;
    }

    public int getRemainingTreasureCount() {
        return remainingTreasureCount;
    }

    public void setRemainingTreasureCount(int remainingTreasureCount) {
        this.remainingTreasureCount = remainingTreasureCount;
    }

    public List<Treasure> getTreasureDeck() {
        return treasureDeck;
    }

    public void setTreasureDeck(List<Treasure> treasureDeck) {
        this.treasureDeck = treasureDeck;
    }

    public List<AchievementType> getAchievements() {
        return achievements;
    }

    public void setAchievements(List<AchievementType> achievements) {
        this.achievements = achievements;
    }

    public List<BonusType> getAvailableBonuses() {
        return availableBonuses;
    }

    public void setAvailableBonuses(List<BonusType> availableBonuses) {
        this.availableBonuses = availableBonuses;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        PlayerState that = (PlayerState) o;
        return remainingTreasureCount == that.remainingTreasureCount &&
               Objects.equals(currentPosition, that.currentPosition) &&
               Objects.equals(homePosition, that.homePosition) &&
               Objects.equals(treasuresFound, that.treasuresFound) &&
               Objects.equals(currentTreasure, that.currentTreasure) &&
               Objects.equals(treasureDeck, that.treasureDeck) &&
               Objects.equals(achievements, that.achievements) &&
               Objects.equals(availableBonuses, that.availableBonuses);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), currentPosition, homePosition, treasuresFound,
                           currentTreasure, remainingTreasureCount, treasureDeck, achievements, availableBonuses);
    }

    @Override
    public String toString() {
        return "PlayerState{" +
               "id='" + getId() + '\'' +
               ", name='" + getName() + '\'' +
               ", color=" + getColor() +
               ", isAdmin=" + isAdmin() +
               ", isReady=" + isReady() +
               ", currentPosition=" + currentPosition +
               ", homePosition=" + homePosition +
               ", treasuresFound=" + treasuresFound +
               ", currentTreasure=" + currentTreasure +
               ", remainingTreasureCount=" + remainingTreasureCount +
               ", treasureDeck=" + treasureDeck +
               ", achievements=" + achievements +
               ", availableBonuses=" + availableBonuses +
               '}';
    }
}

