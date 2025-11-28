package mci.dibse.crazylabyrinth.gameserver.message.event;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.model.enums.EventType;

@Data
@EqualsAndHashCode(callSuper = true)
public class PlayerTurnEvent extends Event {
    private String playerId;
    private Tile extraTile;
    private Integer turnTimeLimitSeconds;

    public PlayerTurnEvent() {
        super(null);
    }

    public PlayerTurnEvent(String playerId, Tile extraTile, Integer turnTimeLimitSeconds) {
        super(EventType.PLAYER_TURN);
        this.playerId = playerId;
        this.extraTile = extraTile;
        this.turnTimeLimitSeconds = turnTimeLimitSeconds;
    }
}
