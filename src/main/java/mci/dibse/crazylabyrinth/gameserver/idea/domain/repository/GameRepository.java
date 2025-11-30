package mci.dibse.crazylabyrinth.gameserver.idea.domain.repository;

import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.Game;

/**
 * Repository interface for managing game persistence and retrieval.
 * <p>
 * Implementations provide methods to store, retrieve, check existence, and clear the game instance.
 * </p>
 */
public interface GameRepository {
    /**
     * Retrieves the currently active game instance.
     * @return the active Game, or null if none exists
     */
    Game getGame();

    /**
     * Saves the provided game instance.
     * @param game the Game to store
     */
    void save(Game game);

    /**
     * Checks if a game instance exists.
     * @return true if a game is stored, false otherwise
     */
    boolean exists();

    /**
     * Clears the stored game instance.
     */
    void clear();
}