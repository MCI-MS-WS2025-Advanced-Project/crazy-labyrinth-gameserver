package mci.dibse.crazylabyrinth.gameserver.application.event;

import mci.dibse.crazylabyrinth.gameserver.application.model.enums.PlayerControlStrategy;

/**
 * Application event published when a player's control strategy changes.
 * <p>
 * This is an application-level event (not a domain event) because
 * control strategy is an application concern, not a domain concept.
 * </p>
 */
public class PlayerControlStrategyChangedEvent extends ApplicationEvent {

    private final String playerId;
    private final PlayerControlStrategy newStrategy;

    public PlayerControlStrategyChangedEvent(String playerId, PlayerControlStrategy newStrategy) {
        super();
        this.playerId = playerId;
        this.newStrategy = newStrategy;
    }

    public String getPlayerId() {
        return playerId;
    }

    public PlayerControlStrategy getNewStrategy() {
        return newStrategy;
    }
}

