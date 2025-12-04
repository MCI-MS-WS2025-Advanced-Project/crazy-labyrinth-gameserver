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
     * The unique identifier of the game whose state changed.
     */
    private final String gameId;

    /**
     * Constructs a GameStateChangedEvent for the specified game.
     * @param gameId the unique identifier of the game
     */
    public GameStateChangedEvent(String gameId) {
        super();
        this.gameId = gameId;
    }

    /**
     * Returns the unique identifier of the game.
     * @return the game ID
     */
    public String getGameId() {
        return gameId;
    }
}
