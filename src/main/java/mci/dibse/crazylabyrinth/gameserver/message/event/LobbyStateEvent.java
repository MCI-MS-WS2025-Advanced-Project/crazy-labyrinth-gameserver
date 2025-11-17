package mci.dibse.crazylabyrinth.gameserver.message.event;

import java.util.List;
import java.util.Objects;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerInfo;
import mci.dibse.crazylabyrinth.gameserver.model.enums.EventType;

public class LobbyStateEvent extends Event {
    private List<PlayerInfo> players;

    public LobbyStateEvent() {
        super(null);
    }

    public LobbyStateEvent(List<PlayerInfo> players) {
        super(EventType.LOBBY_STATE);
        this.players = players;
    }

    public List<PlayerInfo> getPlayers() {
        return players;
    }

    public void setPlayers(List<PlayerInfo> players) {
        this.players = players;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        LobbyStateEvent that = (LobbyStateEvent) o;
        return Objects.equals(players, that.players);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), players);
    }

    @Override
    public String toString() {
        return "LobbyStateEvent{" +
               "players=" + players +
               ", type=" + getType() +
               '}';
    }
}

