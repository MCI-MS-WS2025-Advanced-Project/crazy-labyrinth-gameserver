package mci.dibse.crazylabyrinth.gameserver.idea.domain.repository;

import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.Game;

public interface GameRepository {
    Game getGame();
    void save(Game game);
    boolean exists();
    void clear();
}