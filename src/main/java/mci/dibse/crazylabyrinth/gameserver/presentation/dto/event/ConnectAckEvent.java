package mci.dibse.crazylabyrinth.gameserver.presentation.dto.event;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.EventType;

/**
 * Presentation event sent to a player confirming successful connection.
 * <p>
 * Sent immediately after a new player connects, containing their assigned identifier token.
 * The client should persist this token for reconnection attempts to running games.
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ConnectAckEvent extends Event {
    /**
     * The identifier token assigned to the newly connected player.
     * This token can be used to reconnect to a running game.
     */
    private String identifierToken;

    /**
     * Constructs a ConnectAckEvent for deserialization.
     */
    public ConnectAckEvent() {
        super(EventType.CONNECT_ACK);
    }

    /**
     * Constructs a ConnectAckEvent with the assigned identifier token.
     * @param identifierToken the identifier token assigned to the connecting player
     */
    public ConnectAckEvent(String identifierToken) {
        super(EventType.CONNECT_ACK);
        this.identifierToken = identifierToken;
    }
}
