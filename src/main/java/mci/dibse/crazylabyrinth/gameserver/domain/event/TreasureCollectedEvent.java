package mci.dibse.crazylabyrinth.gameserver.domain.event;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Treasure;

/**
 * Domain event fired when a player collects a treasure.
 */
public class TreasureCollectedEvent extends DomainEvent {

    private final String gameId;
    private final String playerId;
    private final Treasure treasure;

    public TreasureCollectedEvent(String gameId, String playerId, Treasure treasure) {
        super();
        this.gameId = gameId;
        this.playerId = playerId;
        this.treasure = treasure;
    }

    public String getGameId() {
        return gameId;
    }

    public String getPlayerId() {
        return playerId;
    }

    public Treasure getTreasure() {
        return treasure;
    }
}

