package mci.dibse.crazylabyrinth.gameserver.message.event;

import mci.dibse.crazylabyrinth.gameserver.model.enums.EventType;
import java.util.Objects;

public class PlayerDisconnectedEvent extends Event {
    private String playerId;

    public PlayerDisconnectedEvent() {
        super(null);
    }

    public PlayerDisconnectedEvent(String playerId) {
        super(EventType.PLAYER_DISCONNECTED);
        this.playerId = playerId;
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        PlayerDisconnectedEvent that = (PlayerDisconnectedEvent) o;
        return Objects.equals(playerId, that.playerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), playerId);
    }

    @Override
    public String toString() {
        return "PlayerDisconnectedEvent{" +
               "playerId='" + playerId + '\'' +
               ", type=" + getType() +
               '}';
    }
}

