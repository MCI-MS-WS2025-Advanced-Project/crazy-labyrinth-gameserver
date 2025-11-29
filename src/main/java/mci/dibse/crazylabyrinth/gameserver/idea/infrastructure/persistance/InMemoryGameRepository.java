package mci.dibse.crazylabyrinth.gameserver.idea.infrastructure.persistance;

import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.repository.GameRepository;
import org.springframework.stereotype.Component;

@Component
public class InMemoryGameRepository implements GameRepository {

    private Game activeGame;

    @Override
    public Game getGame() {
        return activeGame;
    }

    @Override
    public void save(Game game) {
        this.activeGame = game;
    }

    @Override
    public boolean exists() {
        return activeGame != null;
    }

    @Override
    public void clear() {
        this.activeGame = null;
    }
}