package mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.EventType;

@Data
@EqualsAndHashCode(callSuper = true)
public class PlayerDisconnectedEvent extends Event {
    private String playerId;

    public PlayerDisconnectedEvent() {
        super(EventType.PLAYER_DISCONNECTED);
    }

    public PlayerDisconnectedEvent(String playerId) {
        super(EventType.PLAYER_DISCONNECTED);
        this.playerId = playerId;
    }
}
