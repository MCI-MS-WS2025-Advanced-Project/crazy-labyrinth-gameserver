package mci.dibse.crazylabyrinth.gameserver.domain.event;

/**
 * Event indicating that the game state has changed and clients should be notified.
 * This event is published once at the end of each action to trigger a single game state update notification.
 * Unlike fine-grained events (BoardShiftedEvent, PlayerMovedEvent, etc.) that represent specific domain changes,
 * this event serves as a signal to the application layer to send a consolidated state update to clients.
 */
public class GameStateChangedEvent extends DomainEvent {

    private final String gameId;

    public GameStateChangedEvent(String gameId) {
        super();
        this.gameId = gameId;
    }

    public String getGameId() {
        return gameId;
    }
}

