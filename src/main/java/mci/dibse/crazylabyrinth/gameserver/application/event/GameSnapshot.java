package mci.dibse.crazylabyrinth.gameserver.application.event;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Game; // Adjust import based on your domain structure

/**
 * Represents a snapshot of the game state intended for external notification.
 * This event is used to synchronize the client with the current state of the game.
 */
public class GameSnapshot extends ApplicationEvent {

    private final Game game;
    private final Type type;

    public enum Type {
        START,
        UPDATE
    }

    public GameSnapshot(Game game, Type type) {
        super();
        this.game = game;
        this.type = type;
    }

    public Game getGame() {
        return game;
    }

    public Type getType() {
        return type;
    }
}