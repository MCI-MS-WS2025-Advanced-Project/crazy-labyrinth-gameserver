package mci.dibse.crazylabyrinth.gameserver.presentation.dto.event;

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.PlayerInfoDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.EventType;

/**
 * Presentation event representing the current lobby state.
 * <p>
 * Sent to all clients whenever players join or leave the lobby.
 * Contains the current list of players and their session information.
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class LobbyStateEvent extends Event {
    /**
     * The current list of players in the lobby with their information.
     */
    private List<PlayerInfoDTO> players;

    /**
     * Constructs a LobbyStateEvent for deserialization.
     */
    public LobbyStateEvent() {
        super(EventType.LOBBY_STATE);
    }

    /**
     * Constructs a LobbyStateEvent with the current lobby players.
     * @param players the list of players in the lobby
     */
    public LobbyStateEvent(List<PlayerInfoDTO> players) {
        super(EventType.LOBBY_STATE);
        this.players = players;
    }
}
