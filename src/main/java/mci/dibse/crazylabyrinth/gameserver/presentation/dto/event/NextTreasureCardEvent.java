package mci.dibse.crazylabyrinth.gameserver.presentation.dto.event;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.TreasureDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.EventType;

/**
 * Presentation event sent to a specific player with their next target treasure.
 * <p>
 * Contains the next treasure card to find. Sent to the player when they complete
 * a treasure or when the game starts.
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class NextTreasureCardEvent extends Event {
    /**
     * The next treasure card the player should find.
     */
    private TreasureDTO treasure;

    /**
     * Constructs a NextTreasureCardEvent for deserialization.
     */
    public NextTreasureCardEvent() {
        super(EventType.NEXT_TREASURE);
    }

    /**
     * Constructs a NextTreasureCardEvent with the next treasure.
     * @param treasure the next treasure card for the player
     */
    public NextTreasureCardEvent(TreasureDTO treasure) {
        super(EventType.NEXT_TREASURE);
        this.treasure = treasure;
    }
}
