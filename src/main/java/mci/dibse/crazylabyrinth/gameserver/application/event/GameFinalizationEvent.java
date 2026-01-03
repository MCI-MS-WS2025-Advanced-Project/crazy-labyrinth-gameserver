package mci.dibse.crazylabyrinth.gameserver.application.event;

/**
 * Application event that triggers game finalization after the final game snapshot has been sent.
 * This ensures clients receive the final game state before the game over notification.
 */
public class GameFinalizationEvent extends ApplicationEvent {

    private final String gameId;

    public GameFinalizationEvent(String gameId) {
        super();
        this.gameId = gameId;
    }

    public String getGameId() {
        return gameId;
    }
}

