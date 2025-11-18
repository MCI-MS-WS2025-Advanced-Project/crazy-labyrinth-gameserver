package mci.dibse.crazylabyrinth.gameserver.model;

import java.util.List;
import java.util.Objects;
import mci.dibse.crazylabyrinth.gameserver.model.enums.Direction;

public class Tile {
    private List<Direction> entrances;
    private Treasure treasure;
    private Bonus bonus;
    private boolean isFixed = false;

    public Tile() {
    }

    public Tile(List<Direction> entrances, Treasure treasure, Bonus bonus, boolean isFixed) {
        this.entrances = entrances;
        this.treasure = treasure;
        this.bonus = bonus;
        this.isFixed = isFixed;
    }

    public List<Direction> getEntrances() {
        return entrances;
    }

    public void setEntrances(List<Direction> entrances) {
        this.entrances = entrances;
    }

    public Treasure getTreasure() {
        return treasure;
    }

    public void setTreasure(Treasure treasure) {
        this.treasure = treasure;
    }

    public Bonus getBonus() {
        return bonus;
    }

    public void setBonus(Bonus bonus) {
        this.bonus = bonus;
    }

    public boolean isFixed() {
        return isFixed;
    }

    public void setFixed(boolean fixed) {
        isFixed = fixed;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Tile tile = (Tile) o;
        return isFixed == tile.isFixed &&
               Objects.equals(entrances, tile.entrances) &&
               Objects.equals(treasure, tile.treasure) &&
               Objects.equals(bonus, tile.bonus);
    }

    @Override
    public int hashCode() {
        return Objects.hash(entrances, treasure, bonus, isFixed);
    }

    @Override
    public String toString() {
        return "Tile{" +
               "entrances=" + entrances +
               ", treasure=" + treasure +
               ", bonus=" + bonus +
               ", isFixed=" + isFixed +
               '}';
    }
}

