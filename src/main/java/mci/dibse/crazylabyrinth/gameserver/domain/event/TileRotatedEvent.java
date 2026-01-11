package mci.dibse.crazylabyrinth.gameserver.domain.event;

public class TileRotatedEvent extends DomainEvent {

    private final String gameId;
    private final String playerId;

    public TileRotatedEvent(String gameId, String playerId) {
        super();
        this.gameId = gameId;
        this.playerId = playerId;
    }

    public String getGameId() {
        return gameId;
    }

    public String getPlayerId() {
        return playerId;
    }
}