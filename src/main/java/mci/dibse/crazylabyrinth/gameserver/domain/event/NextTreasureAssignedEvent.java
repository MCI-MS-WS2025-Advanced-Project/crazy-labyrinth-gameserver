package mci.dibse.crazylabyrinth.gameserver.domain.event;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Treasure;

/**
 * Domain event fired when a player is assigned their next treasure target.
 * This occurs as a direct consequence of collecting a treasure - the player
 * automatically reveals the next treasure from their personal deck.
 */
public class NextTreasureAssignedEvent extends DomainEvent {

    private final String gameId;
    private final String playerId;
    private final Treasure nextTreasure;

    public NextTreasureAssignedEvent(String gameId, String playerId, Treasure nextTreasure) {
        super();
        this.gameId = gameId;
        this.playerId = playerId;
        this.nextTreasure = nextTreasure;
    }

    public String getGameId() {
        return gameId;
    }

    public String getPlayerId() {
        return playerId;
    }

    public Treasure getNextTreasure() {
        return nextTreasure;
    }
}

