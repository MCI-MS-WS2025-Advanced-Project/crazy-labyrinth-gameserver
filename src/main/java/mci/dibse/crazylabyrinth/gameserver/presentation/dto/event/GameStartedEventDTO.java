package mci.dibse.crazylabyrinth.gameserver.presentation.dto.event;

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.GameBoardDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.PlayerStateDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.EventTypeDTO;

/**
 * Presentation event indicating that the game has started.
 * <p>
 * Sent to all clients with initial game state including the board and all players.
 * Clients use this to initialize their game view.
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class GameStartedEventDTO extends EventDTO {
    /**
     * The initial game board state.
     */
    private GameBoardDTO initialBoard;

    /**
     * The initial state of all players.
     */
    private List<PlayerStateDTO> players;

    /**
     * Constructs a GameStartedEvent for deserialization.
     */
    public GameStartedEventDTO() {
        super(EventTypeDTO.GAME_STARTED);
    }

    /**
     * Constructs a GameStartedEvent with initial game state.
     * @param initialBoard the initial board configuration
     * @param players the initial state of all players
     */
    public GameStartedEventDTO(GameBoardDTO initialBoard, List<PlayerStateDTO> players) {
        super(EventTypeDTO.GAME_STARTED);
        this.initialBoard = initialBoard;
        this.players = players;
    }
}
