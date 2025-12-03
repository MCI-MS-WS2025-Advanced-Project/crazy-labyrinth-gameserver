package mci.dibse.crazylabyrinth.gameserver.infrastructure.adapter;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.springframework.stereotype.Component;

/**
 * Thread-safe in-memory adapter implementing the GameRepositoryPort.
 * <p>
 * Stores a single active game instance in memory with synchronized access to prevent race conditions.
 * All public methods are synchronized to ensure thread-safe operations across multiple concurrent threads
 * including WebSocket connections, timer events, and AI turn execution.
 * </p>
 * <p>
 * This is an infrastructure adapter - a concrete implementation of the domain repository port,
 * providing simple in-memory persistence suitable for single-server deployments.
 * </p>
 */
@Component
public class InMemoryGameRepositoryAdapter implements GameRepositoryPort {

    /**
     * The currently active game instance stored in memory.
     * Access is controlled through synchronized methods to prevent concurrent modification issues.
     */
    private Game activeGame;

    /**
     * Retrieves the currently active game instance in a thread-safe manner.
     * @return the active Game, or null if none exists
     */
    @Override
    public synchronized Game getGame() {
        return activeGame;
    }

    /**
     * Saves the provided game instance as the active game in a thread-safe manner.
     * <p>
     * Synchronized to prevent lost updates when multiple threads attempt to save game state simultaneously.
     * </p>
     * @param game the Game to store
     */
    @Override
    public synchronized void save(Game game) {
        this.activeGame = game;
    }

    /**
     * Checks if an active game instance currently exists in memory in a thread-safe manner.
     * @return true if a game is stored, false otherwise
     */
    @Override
    public synchronized boolean exists() {
        return activeGame != null;
    }

    /**
     * Clears the active game instance from memory in a thread-safe manner.
     */
    @Override
    public synchronized void clear() {
        this.activeGame = null;
    }
}