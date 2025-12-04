package mci.dibse.crazylabyrinth.gameserver.domain.event;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Treasure;

/**
 * Domain event indicating that a player has been assigned their next target treasure.
 * <p>
 * This event is published when a player collects their current target treasure and
 * advances to the next treasure in their deck.
 * </p>
 */
public class NextTreasureAssignedEvent extends DomainEvent {

    /**
     * The ID of the game in which the treasure assignment occurred.
     */
    private final String gameId;

    /**
     * The ID of the player who was assigned the next treasure.
     */
    private final String playerId;

    /**
     * The next treasure that the player must find.
     */
    private final Treasure nextTreasure;

    /**
     * Constructs a NextTreasureAssignedEvent for the specified treasure assignment.
     * @param gameId the ID of the game
     * @param playerId the ID of the player being assigned the treasure
     * @param nextTreasure the next treasure target
     */
    public NextTreasureAssignedEvent(String gameId, String playerId, Treasure nextTreasure) {
        super();
        this.gameId = gameId;
        this.playerId = playerId;
        this.nextTreasure = nextTreasure;
    }

    /**
     * Returns the ID of the game in which the treasure assignment occurred.
     * @return the game ID
     */
    public String getGameId() {
        return gameId;
    }

    /**
     * Returns the ID of the player who was assigned the treasure.
     * @return the player ID
     */
    public String getPlayerId() {
        return playerId;
    }

    /**
     * Returns the next treasure that the player must find.
     * @return the next treasure target
     */
    public Treasure getNextTreasure() {
        return nextTreasure;
    }
}
