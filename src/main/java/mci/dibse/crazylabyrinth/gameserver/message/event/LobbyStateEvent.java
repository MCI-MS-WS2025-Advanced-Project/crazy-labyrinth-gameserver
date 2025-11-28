package mci.dibse.crazylabyrinth.gameserver.message.event;

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerInfo;
import mci.dibse.crazylabyrinth.gameserver.model.enums.EventType;

@Data
@EqualsAndHashCode(callSuper = true)
public class LobbyStateEvent extends Event {
    private List<PlayerInfo> players;

    public LobbyStateEvent() {
        super(null);
    }

    public LobbyStateEvent(List<PlayerInfo> players) {
        super(EventType.LOBBY_STATE);
        this.players = players;
    }
}
