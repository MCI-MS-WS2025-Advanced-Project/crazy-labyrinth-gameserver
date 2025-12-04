package mci.dibse.crazylabyrinth.gameserver.application.event;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;

/**
 * Application event published when the game state changes.
 * <p>
 * Signals that significant game state has changed and the complete game state
 * should be broadcast to all connected clients. Contains the updated game object
 * to avoid redundant repository fetches since the publisher has just modified
 * and saved the game.
 * </p>
 */
public class GameStateChangedEvent extends ApplicationEvent {

    /**
     * The game whose state changed.
     */
    private final Game game;

    /**
     * Constructs a GameStateChangedEvent for the specified game.
     * @param game the game that changed
     */
    public GameStateChangedEvent(Game game) {
        super();
        this.game = game;
    }

    /**
     * Returns the game whose state changed.
     * @return the game
     */
    public Game getGame() {
        return game;
    }
}
