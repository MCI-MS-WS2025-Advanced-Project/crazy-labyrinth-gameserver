package mci.dibse.crazylabyrinth.gameserver.application.event;

import mci.dibse.crazylabyrinth.gameserver.application.model.enums.PlayerControlStrategy;

/**
 * Application event published when a player's control strategy changes.
 * <p>
 * Control strategy changes include transitions between human and AI control.
 * Used to update game orchestration and client notifications.
 * </p>
 */
public class PlayerControlStrategyChangedEvent extends ApplicationEvent {

    /**
     * The ID of the player whose control strategy changed.
     */
    private final String playerId;

    /**
     * The new control strategy for the player.
     */
    private final PlayerControlStrategy newStrategy;

    /**
     * Constructs a PlayerControlStrategyChangedEvent for the strategy change.
     * @param playerId the ID of the player whose strategy changed
     * @param newStrategy the new control strategy for the player
     */
    public PlayerControlStrategyChangedEvent(String playerId, PlayerControlStrategy newStrategy) {
        super();
        this.playerId = playerId;
        this.newStrategy = newStrategy;
    }

    /**
     * Returns the ID of the player whose strategy changed.
     * @return the player ID
     */
    public String getPlayerId() {
        return playerId;
    }

    /**
     * Returns the new control strategy for the player.
     * @return the new control strategy
     */
    public PlayerControlStrategy getNewStrategy() {
        return newStrategy;
    }
}
