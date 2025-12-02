package mci.dibse.crazylabyrinth.gameserver.infrastructure.persistance;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepository;
import org.springframework.stereotype.Component;

/**
 * Thread-safe in-memory implementation of the GameRepository interface.
 * <p>
 * Stores a single active game instance in memory with synchronized access to prevent race conditions.
 * All public methods are synchronized to ensure thread-safe operations when:
 * - Multiple WebSocket connections access the game simultaneously
 * - Timer events trigger game state changes
 * - AI turns execute concurrently
 * </p>
 * <p>
 * Addresses Issue #1.3: Thread Safety Issues in Domain Model
 * </p>
 */
@Component
public class InMemoryGameRepository implements GameRepository {

    /**
     * The currently active game instance stored in memory.
     * Access is synchronized to prevent concurrent modification issues.
     */
    private Game activeGame;

    /**
     * Lock object for fine-grained synchronization.
     * Using a dedicated lock allows for potential future optimization with ReadWriteLock.
     */
    private final Object gameLock = new Object();

    /**
     * Retrieves the currently active game instance in a thread-safe manner.
     *
     * @return the active Game, or null if none exists
     */
    @Override
    public synchronized Game getGame() {
        return activeGame;
    }

    /**
     * Saves the provided game instance as the active game in a thread-safe manner.
     * This method is synchronized to prevent lost updates when multiple threads
     * attempt to save game state simultaneously.
     *
     * @param game the Game to store
     */
    @Override
    public synchronized void save(Game game) {
        this.activeGame = game;
    }

    /**
     * Checks if an active game instance exists in memory in a thread-safe manner.
     *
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

    /**
     * Performs an atomic operation on the game if it exists.
     * This method ensures thread-safe read-modify-write operations.
     *
     * @param operation the operation to perform on the game
     * @return true if operation was performed, false if no game exists
     */
    public synchronized boolean executeAtomic(java.util.function.Consumer<Game> operation) {
        if (activeGame != null) {
            operation.accept(activeGame);
            return true;
        }
        return false;
    }
}