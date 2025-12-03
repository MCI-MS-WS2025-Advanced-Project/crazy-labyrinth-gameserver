package mci.dibse.crazylabyrinth.gameserver.application.event;

/**
 * Application event signaling that game state should be broadcast to all clients.
 *
 * This is an APPLICATION event, not a domain event, because:
 * - It represents a notification/coordination concern
 * - Domain shouldn't care about "who needs to be notified"
 * - It consolidates multiple domain events for efficient notifications
 *
 * Purpose:
 * - Prevents multiple WebSocket messages per player action
 * - Provides a clear synchronization point for UI updates
 * - Consolidates fine-grained domain events into single notification
 *
 * Emitted by: Application services after completing a player action
 * Consumed by: ApplicationEventHandler to trigger notifications
 */
public class GameStateChangedEvent extends ApplicationEvent {

    private final String gameId;

    public GameStateChangedEvent(String gameId) {
        super();
        this.gameId = gameId;
    }

    public String getGameId() {
        return gameId;
    }
}

