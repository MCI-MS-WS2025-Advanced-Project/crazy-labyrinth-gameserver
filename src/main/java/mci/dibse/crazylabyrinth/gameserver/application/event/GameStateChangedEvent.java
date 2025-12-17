package mci.dibse.crazylabyrinth.gameserver.application.event;

/**
 * Application event published when the game state changes.
 * <p>
 * Signals that significant game state has changed and the complete game state
 * should be broadcast to all connected clients.
 * </p>
 */
public class GameStateChangedEvent extends ApplicationEvent {

    /**
     * The ID of the game whose state changed.
     */
    private final String gameId;

    /**
     * Constructs a GameStateChangedEvent for the specified game.
     * @param gameId the ID of the game that changed
     */
    public GameStateChangedEvent(String gameId) {
        super();
        this.gameId = gameId;
    }

    /**
     * Returns the ID of the game whose state changed.
     * @return the game ID
     */
    public String getGameId() {
        return gameId;
    }
}
