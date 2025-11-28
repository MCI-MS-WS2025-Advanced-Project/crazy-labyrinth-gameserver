package mci.dibse.crazylabyrinth.gameserver.message.event;

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.model.GameBoard;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerState;
import mci.dibse.crazylabyrinth.gameserver.model.enums.EventType;
import mci.dibse.crazylabyrinth.gameserver.model.enums.TurnState;

@Data
@EqualsAndHashCode(callSuper = true)
public class GameStateUpdateEvent extends Event {
    private GameBoard board;
    private List<PlayerState> players;
    private String currentPlayerId;
    private TurnState currentTurnState;

    public GameStateUpdateEvent() {
        super(null);
    }

    public GameStateUpdateEvent(
            GameBoard board,
            List<PlayerState> players,
            String currentPlayerId,
            TurnState currentTurnState) {
        super(EventType.GAME_STATE_UPDATE);
        this.board = board;
        this.players = players;
        this.currentPlayerId = currentPlayerId;
        this.currentTurnState = currentTurnState;
    }
}
