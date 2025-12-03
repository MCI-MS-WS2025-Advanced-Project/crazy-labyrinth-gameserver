package mci.dibse.crazylabyrinth.gameserver.application.event;

import mci.dibse.crazylabyrinth.gameserver.application.dto.game.Tile;

/**
 * Application event fired when a player's turn starts.
 * Contains timer information which is an application concern, not a domain concern.
 * <p>
 * Uses DTOs instead of domain models to maintain clean architecture boundaries.
 * This event should be emitted by application services after mapping domain models to DTOs.
 * </p>
 */
public class PlayerTurnStartedEvent extends ApplicationEvent {

    private final String currentPlayerId;
    private final String currentPlayerName;
    private final Tile spareTile;
    private final Integer turnTimeLimitSeconds;

    public PlayerTurnStartedEvent(String currentPlayerId, String currentPlayerName,
                                  Tile spareTile, Integer turnTimeLimitSeconds) {
        super();
        this.currentPlayerId = currentPlayerId;
        this.currentPlayerName = currentPlayerName;
        this.spareTile = spareTile;
        this.turnTimeLimitSeconds = turnTimeLimitSeconds;
    }

    public String getCurrentPlayerId() {
        return currentPlayerId;
    }

    public String getCurrentPlayerName() {
        return currentPlayerName;
    }

    public Tile getSpareTile() {
        return spareTile;
    }

    public Integer getTurnTimeLimitSeconds() {
        return turnTimeLimitSeconds;
    }
}

