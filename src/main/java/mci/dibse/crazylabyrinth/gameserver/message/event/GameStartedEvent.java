package mci.dibse.crazylabyrinth.gameserver.message.event;

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.model.GameBoard;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerState;
import mci.dibse.crazylabyrinth.gameserver.model.enums.EventType;

@Data
@EqualsAndHashCode(callSuper = true)
public class GameStartedEvent extends Event {
    private GameBoard initialBoard;
    private List<PlayerState> players;

    public GameStartedEvent() {
        super(null);
    }

    public GameStartedEvent(GameBoard initialBoard, List<PlayerState> players) {
        super(EventType.GAME_STARTED);
        this.initialBoard = initialBoard;
        this.players = players;
    }
}
