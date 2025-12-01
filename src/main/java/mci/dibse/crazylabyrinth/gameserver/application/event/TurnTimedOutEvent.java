package mci.dibse.crazylabyrinth.gameserver.application.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * Event that is published when a player's turn has timed out.
 */
@Getter
public class TurnTimedOutEvent extends ApplicationEvent {
    private final String playerId;

    public TurnTimedOutEvent(Object source, String playerId) {
        super(source);
        this.playerId = playerId;
    }

}