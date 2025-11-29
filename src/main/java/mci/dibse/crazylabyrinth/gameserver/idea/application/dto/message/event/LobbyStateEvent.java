package mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event;

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.PlayerInfo;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.EventType;

@Data
@EqualsAndHashCode(callSuper = true)
public class LobbyStateEvent extends Event {
    private List<PlayerInfo> players;

    public LobbyStateEvent() {
        super(EventType.LOBBY_STATE);
    }

    public LobbyStateEvent(List<PlayerInfo> players) {
        super(EventType.LOBBY_STATE);
        this.players = players;
    }
}
