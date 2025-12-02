package mci.dibse.crazylabyrinth.gameserver.application.event;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Treasure;

/**
 * Application event fired when a player is assigned their next treasure target.
 * This is an application concern related to player-specific notifications.
 */
public class NextTreasureAssignedEvent extends ApplicationEvent {

    private final String playerId;
    private final Treasure treasure;

    public NextTreasureAssignedEvent(String playerId, Treasure treasure) {
        super();
        this.playerId = playerId;
        this.treasure = treasure;
    }

    public String getPlayerId() {
        return playerId;
    }

    public Treasure getTreasure() {
        return treasure;
    }
}

