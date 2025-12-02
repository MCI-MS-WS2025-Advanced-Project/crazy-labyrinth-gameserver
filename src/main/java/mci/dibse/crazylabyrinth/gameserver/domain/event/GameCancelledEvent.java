package mci.dibse.crazylabyrinth.gameserver.domain.event;

/**
 * Domain event fired when a game is cancelled (e.g., all players are AI-controlled).
 */
public class GameCancelledEvent extends DomainEvent {

    private final String gameId;
    private final String reason;

    public GameCancelledEvent(String gameId, String reason) {
        super();
        this.gameId = gameId;
        this.reason = reason;
    }

    public String getGameId() {
        return gameId;
    }

    public String getReason() {
        return reason;
    }
}

