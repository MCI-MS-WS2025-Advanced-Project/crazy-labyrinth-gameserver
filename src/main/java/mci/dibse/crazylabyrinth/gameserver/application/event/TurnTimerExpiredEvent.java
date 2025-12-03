package mci.dibse.crazylabyrinth.gameserver.application.event;

import lombok.Getter;

/**
 * Application event published when a player's turn timer expires.
 * <p>
 * Indicates that a player has exceeded their allotted turn time. The application layer
 * uses this event to trigger timeout handling, which may involve disconnecting the player
 * or switching to AI control.
 * </p>
 */
@Getter
public class TurnTimerExpiredEvent extends ApplicationEvent {

    /**
     * The ID of the player whose turn timed out.
     */
    private final String playerId;

    /**
     * Constructs a TurnTimerExpiredEvent for the specified player.
     * @param playerId the ID of the player whose turn has timed out
     */
    public TurnTimerExpiredEvent(String playerId) {
        super();
        this.playerId = playerId;
    }
}
