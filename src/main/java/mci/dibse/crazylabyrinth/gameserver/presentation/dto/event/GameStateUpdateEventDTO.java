package mci.dibse.crazylabyrinth.gameserver.presentation.dto.event;

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.EventTypeDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.CurrentTurnInfoDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.GameBoardDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.PlayerStateDTO;

/**
 * Event representing a game state update.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class GameStateUpdateEventDTO extends AbstractGameStateEventDTO {

    /**
     * Constructs a GameStateUpdateEvent with the given parameters.
     *
     * @param board the current board state
     * @param players the current state of all players
     * @param currentTurnInfo the current turn phase information
     * @param gameEndTime the time when the game is set to end
     */
    public GameStateUpdateEventDTO(
            GameBoardDTO board,
            List<PlayerStateDTO> players,
            CurrentTurnInfoDTO currentTurnInfo,
            String gameEndTime) {
        super(EventTypeDTO.GAME_STATE_UPDATE, board, players, currentTurnInfo, gameEndTime);
    }
}
