package mci.dibse.crazylabyrinth.gameserver.presentation.dto.event;

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.PlayerInfoDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.EventTypeDTO;

/**
 * Presentation event representing the current lobby state.
 * <p>
 * Sent to all clients whenever players join or leave the lobby.
 * Contains the current list of players and their session information.
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class LobbyStateEventDTO extends EventDTO {
    /**
     * The current list of players in the lobby with their information.
     */
    private List<PlayerInfoDTO> players;

    /**
     * Constructs a LobbyStateEvent for deserialization.
     */
    public LobbyStateEventDTO() {
        super(EventTypeDTO.LOBBY_STATE);
    }

    /**
     * Constructs a LobbyStateEvent with the current lobby players.
     * @param players the list of players in the lobby
     */
    public LobbyStateEventDTO(List<PlayerInfoDTO> players) {
        super(EventTypeDTO.LOBBY_STATE);
        this.players = players;
    }
}
