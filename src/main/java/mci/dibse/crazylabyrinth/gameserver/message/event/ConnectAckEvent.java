package mci.dibse.crazylabyrinth.gameserver.message.event;

import mci.dibse.crazylabyrinth.gameserver.model.enums.EventType;
import java.util.Objects;

public class ConnectAckEvent extends Event {
    private String playerId;

    public ConnectAckEvent() {
        super(null);
    }

    public ConnectAckEvent(String playerId) {
        super(EventType.CONNECT_ACK);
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
        ConnectAckEvent that = (ConnectAckEvent) o;
        return Objects.equals(playerId, that.playerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), playerId);
    }

    @Override
    public String toString() {
        return "ConnectAckEvent{" +
               "playerId='" + playerId + '\'' +
               ", type=" + getType() +
               '}';
    }
}

