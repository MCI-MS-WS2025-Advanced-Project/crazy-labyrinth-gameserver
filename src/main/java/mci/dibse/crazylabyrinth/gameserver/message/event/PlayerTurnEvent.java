package mci.dibse.crazylabyrinth.gameserver.message.event;

import mci.dibse.crazylabyrinth.gameserver.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.model.enums.EventType;
import java.util.Objects;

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

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    public Tile getExtraTile() {
        return extraTile;
    }

    public void setExtraTile(Tile extraTile) {
        this.extraTile = extraTile;
    }

    public Integer getTurnTimeLimitSeconds() {
        return turnTimeLimitSeconds;
    }

    public void setTurnTimeLimitSeconds(Integer turnTimeLimitSeconds) {
        this.turnTimeLimitSeconds = turnTimeLimitSeconds;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        PlayerTurnEvent that = (PlayerTurnEvent) o;
        return Objects.equals(playerId, that.playerId) &&
               Objects.equals(extraTile, that.extraTile) &&
               Objects.equals(turnTimeLimitSeconds, that.turnTimeLimitSeconds);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), playerId, extraTile, turnTimeLimitSeconds);
    }

    @Override
    public String toString() {
        return "PlayerTurnEvent{" +
               "playerId='" + playerId + '\'' +
               ", extraTile=" + extraTile +
               ", turnTimeLimitSeconds=" + turnTimeLimitSeconds +
               ", type=" + getType() +
               '}';
    }
}

