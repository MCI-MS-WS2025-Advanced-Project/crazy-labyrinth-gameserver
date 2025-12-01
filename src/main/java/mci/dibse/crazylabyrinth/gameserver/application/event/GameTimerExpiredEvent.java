package mci.dibse.crazylabyrinth.gameserver.application.event;

import org.springframework.context.ApplicationEvent;

/**
 * Event that is published when the game timer has ended.
 */
public class GameTimerExpiredEvent extends ApplicationEvent {
    public GameTimerExpiredEvent(Object source) {
        super(source);
    }
}
