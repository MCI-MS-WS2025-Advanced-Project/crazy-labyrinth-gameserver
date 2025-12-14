package mci.dibse.crazylabyrinth.gameserver.presentation.dto.event;

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.EventTypeDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.CurrentTurnInfoDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.GameBoardDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.PlayerStateDTO;

/**
 * Abstract base class for game state-related events.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public abstract class AbstractGameStateEventDTO extends EventDTO {
    /**
     * The current board state.
     */
    private GameBoardDTO board;

    /**
     * The current state of all players.
     */
    private List<PlayerStateDTO> players;

    /**
     * The current turn phase information.
     */
    private CurrentTurnInfoDTO currentTurnInfo;

    /**
     * The time when the game is set to end.
     */
    private String gameEndTime;

    /**
     * Default constructor for Lombok compatibility.
     */
    protected AbstractGameStateEventDTO() {
        super(null);
    }

    /**
     * Constructs a game state event with the given parameters.
     *
     * @param eventType the type of the event
     * @param board the current board state
     * @param players the current state of all players
     * @param currentTurnInfo the current turn phase information
     * @param gameEndTime the time when the game is set to end
     */
    protected AbstractGameStateEventDTO(
            EventTypeDTO eventType,
            GameBoardDTO board,
            List<PlayerStateDTO> players,
            CurrentTurnInfoDTO currentTurnInfo,
            String gameEndTime) {
        super(eventType);
        this.board = board;
        this.players = players;
        this.currentTurnInfo = currentTurnInfo;
        this.gameEndTime = gameEndTime;
    }
}
