package mci.dibse.crazylabyrinth.gameserver.application.event;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;

public class GameStateEvent extends ApplicationEvent {
    private final Game game;

    public GameStateEvent(Game game) {
        super();
        this.game = game;
    }

    public Game getGame() {
        return game;
    }
}