package mci.dibse.crazylabyrinth.gameserver.domain.event;

/**
 * Domain event fired when a game finishes.
 */
public class GameFinishedEvent extends DomainEvent {

    private final String gameId;
    private final String winnerId;

    public GameFinishedEvent(String gameId, String winnerId) {
        super();
        this.gameId = gameId;
        this.winnerId = winnerId;
    }

    public String getGameId() {
        return gameId;
    }

    public String getWinnerId() {
        return winnerId;
    }
}

