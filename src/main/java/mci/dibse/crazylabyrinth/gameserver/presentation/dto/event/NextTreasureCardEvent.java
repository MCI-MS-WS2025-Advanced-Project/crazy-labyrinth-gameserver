package mci.dibse.crazylabyrinth.gameserver.presentation.dto.event;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.TreasureDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.EventType;

@Data
@EqualsAndHashCode(callSuper = true)
public class NextTreasureCardEvent extends Event {
    private TreasureDTO treasure;

    public NextTreasureCardEvent() {
        super(EventType.NEXT_TREASURE);
    }

    public NextTreasureCardEvent(TreasureDTO treasure) {
        super(EventType.NEXT_TREASURE);
        this.treasure = treasure;
    }
}
