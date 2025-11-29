package mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.EventType;

@Data
@EqualsAndHashCode(callSuper = true)
public class ConnectAckEvent extends Event {
    private String playerId;

    public ConnectAckEvent() {
        super(EventType.CONNECT_ACK);
    }

    public ConnectAckEvent(String playerId) {
        super(EventType.CONNECT_ACK);
        this.playerId = playerId;
    }
}
