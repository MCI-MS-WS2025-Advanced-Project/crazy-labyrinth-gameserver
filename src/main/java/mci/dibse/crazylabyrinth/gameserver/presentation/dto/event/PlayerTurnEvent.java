package mci.dibse.crazylabyrinth.gameserver.presentation.dto.event;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.TileDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.EventType;

@Data
@EqualsAndHashCode(callSuper = true)
public class PlayerTurnEvent extends Event {
    private String playerId;
    private TileDTO extraTile;
    private Integer turnTimeLimitSeconds;

    public PlayerTurnEvent() {
        super(EventType.PLAYER_TURN);
    }

    public PlayerTurnEvent(String playerId, TileDTO extraTile, Integer turnTimeLimitSeconds) {
        super(EventType.PLAYER_TURN);
        this.playerId = playerId;
        this.extraTile = extraTile;
        this.turnTimeLimitSeconds = turnTimeLimitSeconds;
    }
}
