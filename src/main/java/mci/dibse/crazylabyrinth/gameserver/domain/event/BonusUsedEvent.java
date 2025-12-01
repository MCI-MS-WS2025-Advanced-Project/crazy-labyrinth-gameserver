package mci.dibse.crazylabyrinth.gameserver.domain.event;

import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;

/**
 * Domain event fired when a player uses a bonus.
 */
public class BonusUsedEvent extends DomainEvent {

    private final String gameId;
    private final String playerId;
    private final BonusType bonusType;

    public BonusUsedEvent(String gameId, String playerId, BonusType bonusType) {
        super();
        this.gameId = gameId;
        this.playerId = playerId;
        this.bonusType = bonusType;
    }

    public String getGameId() {
        return gameId;
    }

    public String getPlayerId() {
        return playerId;
    }

    public BonusType getBonusType() {
        return bonusType;
    }
}

