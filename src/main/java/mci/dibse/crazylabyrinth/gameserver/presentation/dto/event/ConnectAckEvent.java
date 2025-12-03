package mci.dibse.crazylabyrinth.gameserver.presentation.dto.event;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.EventType;

/**
 * Presentation event sent to a player confirming successful connection.
 * <p>
 * Sent immediately after a new player connects, containing their assigned player ID.
 * Allows the client to confirm their connection and bind to the returned ID.
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ConnectAckEvent extends Event {
    /**
     * The player ID assigned to the newly connected player.
     */
    private String playerId;

    /**
     * Constructs a ConnectAckEvent for deserialization.
     */
    public ConnectAckEvent() {
        super(EventType.CONNECT_ACK);
    }

    /**
     * Constructs a ConnectAckEvent with the assigned player ID.
     * @param playerId the player ID assigned to the connecting player
     */
    public ConnectAckEvent(String playerId) {
        super(EventType.CONNECT_ACK);
        this.playerId = playerId;
    }
}
