package mci.dibse.crazylabyrinth.gameserver.domain.event;

/**
 * Domain event fired when the turn advances to the next player.
 */
public class TurnAdvancedEvent extends DomainEvent {

    private final String gameId;
    private final String previousPlayerId;
    private final String currentPlayerId;

    public TurnAdvancedEvent(String gameId, String previousPlayerId, String currentPlayerId) {
        super();
        this.gameId = gameId;
        this.previousPlayerId = previousPlayerId;
        this.currentPlayerId = currentPlayerId;
    }

    public String getGameId() {
        return gameId;
    }

    public String getPreviousPlayerId() {
        return previousPlayerId;
    }

    public String getCurrentPlayerId() {
        return currentPlayerId;
    }
}

