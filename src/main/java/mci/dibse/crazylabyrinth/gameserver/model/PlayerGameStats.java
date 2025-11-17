package mci.dibse.crazylabyrinth.gameserver.model;

import java.util.Objects;

public class PlayerGameStats {
    private int stepsTaken;
    private int tilesPushed;
    private int treasuresCollected;

    public PlayerGameStats() {
    }

    public PlayerGameStats(int stepsTaken, int tilesPushed, int treasuresCollected) {
        this.stepsTaken = stepsTaken;
        this.tilesPushed = tilesPushed;
        this.treasuresCollected = treasuresCollected;
    }

    public int getStepsTaken() {
        return stepsTaken;
    }

    public void setStepsTaken(int stepsTaken) {
        this.stepsTaken = stepsTaken;
    }

    public int getTilesPushed() {
        return tilesPushed;
    }

    public void setTilesPushed(int tilesPushed) {
        this.tilesPushed = tilesPushed;
    }

    public int getTreasuresCollected() {
        return treasuresCollected;
    }

    public void setTreasuresCollected(int treasuresCollected) {
        this.treasuresCollected = treasuresCollected;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PlayerGameStats that = (PlayerGameStats) o;
        return stepsTaken == that.stepsTaken &&
               tilesPushed == that.tilesPushed &&
               treasuresCollected == that.treasuresCollected;
    }

    @Override
    public int hashCode() {
        return Objects.hash(stepsTaken, tilesPushed, treasuresCollected);
    }

    @Override
    public String toString() {
        return "PlayerGameStats{" +
               "stepsTaken=" + stepsTaken +
               ", tilesPushed=" + tilesPushed +
               ", treasuresCollected=" + treasuresCollected +
               '}';
    }
}

