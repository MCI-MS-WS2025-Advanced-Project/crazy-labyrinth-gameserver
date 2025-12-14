package mci.dibse.crazylabyrinth.gameserver.presentation.dto.event;

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.CurrentTurnInfoDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.GameBoardDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.PlayerStateDTO;

import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.EventTypeDTO;

/**
 * Presentation event containing updated game state sent to all clients.
 * <p>
 * Sent whenever significant game state changes (board, player positions, treasures, etc).
 * Contains the complete board and all player states for clients to synchronize.
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class GameStateEventDTO extends EventDTO {
    /**
     * The current board state.
     */
    private GameBoardDTO board;

    /**
     * The current state of all players.
     */
    private List<PlayerStateDTO> players;

    /**
     * The ID of the player whose turn it currently is.
     */
    private String currentPlayerId;

    /**
     * The current turn phase information.
     */
    private CurrentTurnInfoDTO currentTurnInfo;

    /**
     * The time when the game is set to end.
     */
    private String gameEndTime;

    /**
     * Constructs a GameStateUpdateEvent for deserialization.
     */
    public GameStateEventDTO() {
        super(EventTypeDTO.GAME_STATE_UPDATE);
    }

    /**
     * Constructs a GameStateUpdateEvent with current game state.
     * @param board the current board state
     * @param players the current state of all players
     * @param currentPlayerId the ID of the current player
     * @param currentTurnInfo the current turn phase information
     * @param gameEndTime the time when the game is set to end
     */
    public GameStateEventDTO(
            GameBoardDTO board,
            List<PlayerStateDTO> players,
            String currentPlayerId,
            CurrentTurnInfoDTO currentTurnInfo,
            String gameEndTime) {
        super(EventTypeDTO.GAME_STATE_UPDATE);
        this.board = board;
        this.players = players;
        this.currentPlayerId = currentPlayerId;
        this.currentTurnInfo = currentTurnInfo;
        this.gameEndTime = gameEndTime;
    }
}
