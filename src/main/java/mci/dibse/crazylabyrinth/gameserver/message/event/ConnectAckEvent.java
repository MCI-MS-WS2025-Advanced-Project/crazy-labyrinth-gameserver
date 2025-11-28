package mci.dibse.crazylabyrinth.gameserver.message.event;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.model.enums.EventType;

@Data
@EqualsAndHashCode(callSuper = true)
public class ConnectAckEvent extends Event {
    private String playerId;

    public ConnectAckEvent() {
        super(null);
    }

    public ConnectAckEvent(String playerId) {
        super(EventType.CONNECT_ACK);
        this.playerId = playerId;
    }
}
