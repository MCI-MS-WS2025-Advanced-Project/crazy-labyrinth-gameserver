package mci.dibse.crazylabyrinth.gameserver.message.event;

import mci.dibse.crazylabyrinth.gameserver.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.model.enums.EventType;
import java.util.Objects;

public class NextTreasureCardEvent extends Event {
    private Treasure treasure;

    public NextTreasureCardEvent() {
        super(null);
    }

    public NextTreasureCardEvent(Treasure treasure) {
        super(EventType.NEXT_TREASURE);
        this.treasure = treasure;
    }

    public Treasure getTreasure() {
        return treasure;
    }

    public void setTreasure(Treasure treasure) {
        this.treasure = treasure;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        NextTreasureCardEvent that = (NextTreasureCardEvent) o;
        return Objects.equals(treasure, that.treasure);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), treasure);
    }

    @Override
    public String toString() {
        return "NextTreasureCardEvent{" +
               "treasure=" + treasure +
               ", type=" + getType() +
               '}';
    }
}