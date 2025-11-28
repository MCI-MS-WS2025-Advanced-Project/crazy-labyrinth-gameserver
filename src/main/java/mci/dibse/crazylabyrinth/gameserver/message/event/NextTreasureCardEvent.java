package mci.dibse.crazylabyrinth.gameserver.message.event;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.model.enums.EventType;

@Data
@EqualsAndHashCode(callSuper = true)
public class NextTreasureCardEvent extends Event {
    private Treasure treasure;

    public NextTreasureCardEvent() {
        super(null);
    }

    public NextTreasureCardEvent(Treasure treasure) {
        super(EventType.NEXT_TREASURE);
        this.treasure = treasure;
    }
}
