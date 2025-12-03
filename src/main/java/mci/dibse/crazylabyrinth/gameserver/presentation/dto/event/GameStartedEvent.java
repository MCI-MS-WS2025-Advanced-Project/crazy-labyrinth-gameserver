package mci.dibse.crazylabyrinth.gameserver.presentation.dto.event;

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.GameBoardDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.PlayerStateDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.EventType;

@Data
@EqualsAndHashCode(callSuper = true)
public class GameStartedEvent extends Event {
    private GameBoardDTO initialBoard;
    private List<PlayerStateDTO> players;

    public GameStartedEvent() {
        super(EventType.GAME_STARTED);
    }

    public GameStartedEvent(GameBoardDTO initialBoard, List<PlayerStateDTO> players) {
        super(EventType.GAME_STARTED);
        this.initialBoard = initialBoard;
        this.players = players;
    }
}
