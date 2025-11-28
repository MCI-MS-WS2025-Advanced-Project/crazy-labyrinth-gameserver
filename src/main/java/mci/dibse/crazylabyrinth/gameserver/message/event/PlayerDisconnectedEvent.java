package mci.dibse.crazylabyrinth.gameserver.message.event;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.model.enums.EventType;

@Data
@EqualsAndHashCode(callSuper = true)
public class PlayerDisconnectedEvent extends Event {
    private String playerId;

    public PlayerDisconnectedEvent() {
        super(null);
    }

    public PlayerDisconnectedEvent(String playerId) {
        super(EventType.PLAYER_DISCONNECTED);
        this.playerId = playerId;
    }
}
