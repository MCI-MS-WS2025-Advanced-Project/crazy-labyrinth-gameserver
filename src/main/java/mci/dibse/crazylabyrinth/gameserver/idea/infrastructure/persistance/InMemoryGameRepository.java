package mci.dibse.crazylabyrinth.gameserver.idea.infrastructure.persistance;

import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.repository.GameRepository;
import org.springframework.stereotype.Component;

/**
 * In-memory implementation of the GameRepository interface.
 * <p>
 * Stores a single active game instance in memory. Intended for development and testing purposes.
 * </p>
 */
@Component
public class InMemoryGameRepository implements GameRepository {

    /**
     * The currently active game instance stored in memory.
     */
    private Game activeGame;

    /**
     * Retrieves the currently active game instance.
     *
     * @return the active Game, or null if none exists
     */
    @Override
    public Game getGame() {
        return activeGame;
    }

    /**
     * Saves the provided game instance as the active game.
     *
     * @param game the Game to store
     */
    @Override
    public void save(Game game) {
        this.activeGame = game;
    }

    /**
     * Checks if an active game instance exists in memory.
     *
     * @return true if a game is stored, false otherwise
     */
    @Override
    public boolean exists() {
        return activeGame != null;
    }

    /**
     * Clears the active game instance from memory.
     */
    @Override
    public void clear() {
        this.activeGame = null;
    }
}