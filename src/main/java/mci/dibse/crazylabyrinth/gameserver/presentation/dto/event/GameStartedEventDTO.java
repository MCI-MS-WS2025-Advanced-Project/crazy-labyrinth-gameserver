package mci.dibse.crazylabyrinth.gameserver.presentation.dto.event;

import java.util.List;

import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.EventTypeDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.CurrentTurnInfoDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.GameBoardDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.PlayerStateDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Event representing the start of a game.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class GameStartedEventDTO extends AbstractGameStateEventDTO {

    /**
     * Constructs a GameStartedEvent with the given parameters.
     *
     * @param board the current board state
     * @param players the current state of all players
     * @param currentTurnInfo the current turn phase information
     * @param gameEndTime the time when the game is set to end
     */
    public GameStartedEventDTO(
            GameBoardDTO board,
            List<PlayerStateDTO> players,
            CurrentTurnInfoDTO currentTurnInfo,
            String gameEndTime) {
        super(EventTypeDTO.GAME_STARTED, board, players, currentTurnInfo, gameEndTime);
    }
}
