package mci.dibse.crazylabyrinth.gameserver.presentation.dto.event;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.EventTypeDTO;

/**
 * Presentation event sent to a player confirming successful connection.
 * <p>
 * Sent immediately after a new player connects, containing their assigned identifier token.
 * The client should persist this token for reconnection attempts to running games.
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ConnectAckEventDTO extends EventDTO {

    /**
     * The unique identifier assigned to the newly connected player.
     */
    private String playerId;
    /**
     * The identifier token assigned to the newly connected player.
     * This token can be used to reconnect to a running game.
     */
    private String identifierToken;

    /**
     * Constructs a ConnectAckEvent for deserialization.
     */
    public ConnectAckEventDTO() {
        super(EventTypeDTO.CONNECT_ACK);
    }

    /**
     * Constructs a ConnectAckEvent with the assigned identifier token.
     * @param identifierToken the identifier token assigned to the connecting player
     */
    public ConnectAckEventDTO(String playerId, String identifierToken) {
        super(EventTypeDTO.CONNECT_ACK);
        this.playerId = playerId;
        this.identifierToken = identifierToken;
    }
}
