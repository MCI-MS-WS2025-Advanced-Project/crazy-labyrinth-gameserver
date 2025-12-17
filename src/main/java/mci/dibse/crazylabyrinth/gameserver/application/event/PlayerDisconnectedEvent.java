package mci.dibse.crazylabyrinth.gameserver.application.event;

import lombok.Getter;

/**
 * Application event published when a player disconnects from the game.
 * <p>
 * Triggers notification to all other players about the disconnection and may
 * trigger additional cleanup and game state adjustments.
 * </p>
 */
@Getter
public class PlayerDisconnectedEvent extends ApplicationEvent {

    /**
     * The ID of the player who disconnected.
     */
    private final String playerId;

    /**
     * Constructs a PlayerDisconnectedEvent for the disconnected player.
     * @param playerId the ID of the player who disconnected
     */
    public PlayerDisconnectedEvent(String playerId) {
        super();
        this.playerId = playerId;
    }
}
