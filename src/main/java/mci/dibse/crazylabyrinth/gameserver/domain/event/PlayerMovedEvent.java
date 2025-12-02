package mci.dibse.crazylabyrinth.gameserver.domain.event;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;

/**
 * Domain event fired when a player moves their pawn to a new position.
 */
public class PlayerMovedEvent extends DomainEvent {

    private final String gameId;
    private final String playerId;
    private final Coordinates from;
    private final Coordinates to;

    public PlayerMovedEvent(String gameId, String playerId, Coordinates from, Coordinates to) {
        super();
        this.gameId = gameId;
        this.playerId = playerId;
        this.from = from;
        this.to = to;
    }

    public String getGameId() {
        return gameId;
    }

    public String getPlayerId() {
        return playerId;
    }

    public Coordinates getFrom() {
        return from;
    }

    public Coordinates getTo() {
        return to;
    }
}

