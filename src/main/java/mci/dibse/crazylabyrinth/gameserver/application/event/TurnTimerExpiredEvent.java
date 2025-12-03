package mci.dibse.crazylabyrinth.gameserver.application.event;

import lombok.Getter;

/**
 * Event that is published when a player's turn has timed out.
 */
@Getter
public class TurnTimerExpiredEvent extends ApplicationEvent {
    private final String playerId;

    public TurnTimerExpiredEvent(String playerId) {
        super();
        this.playerId = playerId;
    }

}

