package mci.dibse.crazylabyrinth.gameserver.presentation.dto.event;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.EventType;

/**
 * Presentation event sent to all clients when a player disconnects.
 * <p>
 * Contains the ID of the disconnected player to allow clients to update their views.
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PlayerDisconnectedEvent extends Event {
    /**
     * The ID of the player who disconnected.
     */
    private String playerId;

    /**
     * Constructs a PlayerDisconnectedEvent for deserialization.
     */
    public PlayerDisconnectedEvent() {
        super(EventType.PLAYER_DISCONNECTED);
    }

    /**
     * Constructs a PlayerDisconnectedEvent for the disconnected player.
     * @param playerId the ID of the player who disconnected
     */
    public PlayerDisconnectedEvent(String playerId) {
        super(EventType.PLAYER_DISCONNECTED);
        this.playerId = playerId;
    }
}
