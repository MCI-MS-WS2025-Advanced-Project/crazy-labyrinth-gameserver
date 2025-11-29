package mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.EventType;

@Data
@EqualsAndHashCode(callSuper = true)
public class NextTreasureCardEvent extends Event {
    private Treasure treasure;

    public NextTreasureCardEvent() {
        super(EventType.NEXT_TREASURE);
    }

    public NextTreasureCardEvent(Treasure treasure) {
        super(EventType.NEXT_TREASURE);
        this.treasure = treasure;
    }
}
