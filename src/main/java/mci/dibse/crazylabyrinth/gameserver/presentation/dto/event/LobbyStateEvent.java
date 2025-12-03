package mci.dibse.crazylabyrinth.gameserver.presentation.dto.event;

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.PlayerInfoDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.EventType;

@Data
@EqualsAndHashCode(callSuper = true)
public class LobbyStateEvent extends Event {
    private List<PlayerInfoDTO> players;

    public LobbyStateEvent() {
        super(EventType.LOBBY_STATE);
    }

    public LobbyStateEvent(List<PlayerInfoDTO> players) {
        super(EventType.LOBBY_STATE);
        this.players = players;
    }
}
