package mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event;

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.model.GameBoardDTO;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.model.PlayerStateDTO;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.TurnState;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.EventType;

@Data
@EqualsAndHashCode(callSuper = true)
public class GameStateUpdateEvent extends Event {
    private GameBoardDTO board;
    private List<PlayerStateDTO> players;
    private String currentPlayerId;
    private TurnState currentTurnState;

    public GameStateUpdateEvent() {
        super(EventType.GAME_STATE_UPDATE);
    }

    public GameStateUpdateEvent(
            GameBoardDTO board,
            List<PlayerStateDTO> players,
            String currentPlayerId,
            TurnState currentTurnState) {
        super(EventType.GAME_STATE_UPDATE);
        this.board = board;
        this.players = players;
        this.currentPlayerId = currentPlayerId;
        this.currentTurnState = currentTurnState;
    }
}
