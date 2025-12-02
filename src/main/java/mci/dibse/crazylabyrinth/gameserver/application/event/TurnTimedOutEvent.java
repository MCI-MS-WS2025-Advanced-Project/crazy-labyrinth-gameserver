package mci.dibse.crazylabyrinth.gameserver.application.event;

import lombok.Getter;

/**
 * Event that is published when a player's turn has timed out.
 */
@Getter
public class TurnTimedOutEvent extends ApplicationEvent {
    private final String playerId;

    public TurnTimedOutEvent(String playerId) {
        super();
        this.playerId = playerId;
    }

}