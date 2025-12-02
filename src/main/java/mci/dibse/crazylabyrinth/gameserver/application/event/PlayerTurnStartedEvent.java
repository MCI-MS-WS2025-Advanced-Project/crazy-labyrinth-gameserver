package mci.dibse.crazylabyrinth.gameserver.application.event;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Tile;

/**
 * Application event fired when a player's turn starts.
 * Contains timer information which is an application concern, not a domain concern.
 */
public class PlayerTurnStartedEvent extends ApplicationEvent {

    private final Player currentPlayer;
    private final Tile spareTile;
    private final Integer turnTimeLimitSeconds;

    public PlayerTurnStartedEvent(Player currentPlayer, Tile spareTile, Integer turnTimeLimitSeconds) {
        super();
        this.currentPlayer = currentPlayer;
        this.spareTile = spareTile;
        this.turnTimeLimitSeconds = turnTimeLimitSeconds;
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    public Tile getSpareTile() {
        return spareTile;
    }

    public Integer getTurnTimeLimitSeconds() {
        return turnTimeLimitSeconds;
    }
}

