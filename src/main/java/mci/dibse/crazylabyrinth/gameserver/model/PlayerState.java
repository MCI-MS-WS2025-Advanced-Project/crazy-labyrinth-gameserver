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

    /**
     * Check if the player is at the specified position.
     *
     * @param position the position to check
     * @return true if player is at this position
     */
    public boolean isAtPosition(Coordinates position) {
        return currentPosition != null && currentPosition.equals(position);
    }

    /**
     * Check if the player is at their home position.
     *
     * @return true if player is at home
     */
    public boolean isAtHome() {
        return isAtPosition(homePosition);
    }

    /**
     * Move the player to a new position.
     *
     * @param newPosition the new position
     */
    public void moveTo(Coordinates newPosition) {
        this.currentPosition = new Coordinates(newPosition.getX(), newPosition.getY());
    }

    /**
     * Attempt to collect a treasure at the current position.
     *
     * @param tile the tile at the current position
     * @return the next treasure to find, or null if no treasure was collected or no more treasures remain
     */
    public Treasure collectTreasure(Tile tile) {
        if (currentTreasure == null || tile.getTreasure() == null) {
            return null;
        }

        if (tile.getTreasure().equals(currentTreasure)) {
            treasuresFound.add(currentTreasure);
            remainingTreasureCount--;

            // Assign next treasure from the deck
            if (!treasureDeck.isEmpty()) {
                currentTreasure = treasureDeck.remove(0);
                return currentTreasure;
            } else {
                currentTreasure = null;
                return null;
            }
        }

        return null;
    }

    /**
     * Attempt to collect a bonus at the current position.
     *
     * @param tile the tile at the current position
     * @return the bonus type collected, or null if no bonus was collected
     */
    public BonusType collectBonus(Tile tile) {
        if (tile.getBonus() == null) {
            return null;
        }

        BonusType bonusType = tile.getBonus().getType();
        availableBonuses.add(bonusType);
        tile.setBonus(null);
        return bonusType;
    }

    /**
     * Use a bonus of the specified type.
     *
     * @param bonusType the bonus type to use
     * @return true if the bonus was successfully used
     */
    public boolean useBonus(BonusType bonusType) {
        return availableBonuses.remove(bonusType);
    }

    /**
     * Check if the player has a specific bonus available.
     *
     * @param bonusType the bonus type to check
     * @return true if the player has this bonus
     */
    public boolean hasBonus(BonusType bonusType) {
        return availableBonuses.contains(bonusType);
    }

    /**
     * Swap positions with another player.
     *
     * @param otherPlayer the other player to swap with
     */
    public void swapPositionWith(PlayerState otherPlayer) {
        Coordinates temp = this.currentPosition;
        this.currentPosition = otherPlayer.currentPosition;
        otherPlayer.currentPosition = temp;
    }

    /**
     * Check if the player has won (collected all treasures and returned home).
     *
     * @return true if the player has won
     */
    public boolean hasWon() {
        return remainingTreasureCount == 0 && currentTreasure == null && isAtHome();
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

