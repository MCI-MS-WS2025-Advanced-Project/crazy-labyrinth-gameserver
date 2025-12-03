package mci.dibse.crazylabyrinth.gameserver.domain.repository;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;

/**
 * Port interface for game persistence operations using hexagonal/ports-and-adapters architecture.
 * <p>
 * Defines the contract for storing, retrieving, and managing the currently active game instance.
 * Implementations provide the actual persistence mechanism (in-memory, database, etc.).
 * This interface belongs in the domain layer as it represents a domain concern,
 * with actual implementations in the infrastructure/adapter layer.
 * </p>
 */
public interface GameRepositoryPort {
    /**
     * Retrieves the currently active game instance.
     * @return the active Game, or null if no game is currently stored
     */
    Game getGame();

    /**
     * Persists the provided game instance as the current active game.
     * <p>
     * Overwrites any previously stored game.
     * </p>
     * @param game the Game to store
     */
    void save(Game game);

    /**
     * Checks if a game instance is currently stored.
     * @return true if a game exists, false otherwise
     */
    boolean exists();

    /**
     * Removes the currently stored game instance.
     */
    void clear();
}