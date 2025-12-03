package mci.dibse.crazylabyrinth.gameserver.application.event;

import mci.dibse.crazylabyrinth.gameserver.application.dto.notification.GameOver;

/**
 * Application event fired when the game ends and game over notification needs to be sent.
 * Contains ranking information which is calculated at the application layer.
 * <p>
 * Uses DTOs instead of domain models to maintain clean architecture boundaries.
 * This event should be emitted by application services after mapping domain models to DTOs.
 * </p>
 */
public class GameOverNotificationEvent extends ApplicationEvent {

    private final GameOver gameOverData;

    public GameOverNotificationEvent(GameOver gameOverData) {
        super();
        this.gameOverData = gameOverData;
    }

    public GameOver getGameOverData() {
        return gameOverData;
    }
}

