package mci.dibse.crazylabyrinth.gameserver.application.event;

import lombok.Getter;

/**
 * Application event published when a player reconnects to a running game.
 * <p>
 * Triggers sending the current game state to the reconnecting player so they can
 * see the board and continue playing. This is different from PlayerConnectedEvent
 * which is used for initial lobby connections.
 * </p>
 */
@Getter
public class PlayerReconnectedToGameEvent extends ApplicationEvent {

    /**
     * The ID of the player who reconnected.
     */
    private final String playerId;

    /**
     * Constructs a PlayerReconnectedToGameEvent for a player reconnecting to a running game.
     * @param playerId the ID of the player who reconnected
     */
    public PlayerReconnectedToGameEvent(String playerId) {
        super();
        this.playerId = playerId;
    }
}

