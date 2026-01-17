package mci.dibse.crazylabyrinth.gameserver.infrastructure.adapter;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final Logger log = LoggerFactory.getLogger(InMemoryGameRepositoryAdapter.class);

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
        log.debug("Saving game: gameId={}, status={}",
                game != null ? game.getId() : "null",
                game != null ? game.getStatus() : "null");
        this.activeGame = game;
    }

    /**
     * Clears the active game instance from memory in a thread-safe manner.
     */
    @Override
    public synchronized void clear() {
        log.info("Clearing active game from repository");
        this.activeGame = null;
    }
}