package mci.dibse.crazylabyrinth.gameserver.domain.event;

/**
 * Domain event fired when the game starts.
 */
public class GameStartedEvent extends DomainEvent {

    private final String gameId;

    public GameStartedEvent(String gameId) {
        super();
        this.gameId = gameId;
    }

    public String getGameId() {
        return gameId;
    }
}

