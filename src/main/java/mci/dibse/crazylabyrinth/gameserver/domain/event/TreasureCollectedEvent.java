package mci.dibse.crazylabyrinth.gameserver.domain.event;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Treasure;

/**
 * Domain event indicating that a player has collected a treasure from a tile.
 * <p>
 * This event is published when a player moves to a tile containing their current target treasure.
 * </p>
 */
public class TreasureCollectedEvent extends DomainEvent {

    /**
     * The ID of the game in which the treasure was collected.
     */
    private final String gameId;

    /**
     * The ID of the player who collected the treasure.
     */
    private final String playerId;

    /**
     * The treasure that was collected.
     */
    private final Treasure treasure;

    /**
     * Constructs a TreasureCollectedEvent for the specified treasure collection.
     * @param gameId the ID of the game
     * @param playerId the ID of the player collecting the treasure
     * @param treasure the treasure that was collected
     */
    public TreasureCollectedEvent(String gameId, String playerId, Treasure treasure) {
        super();
        this.gameId = gameId;
        this.playerId = playerId;
        this.treasure = treasure;
    }

    /**
     * Returns the ID of the game in which the treasure was collected.
     * @return the game ID
     */
    public String getGameId() {
        return gameId;
    }

    /**
     * Returns the ID of the player who collected the treasure.
     * @return the player ID
     */
    public String getPlayerId() {
        return playerId;
    }

    /**
     * Returns the treasure that was collected.
     * @return the collected treasure
     */
    public Treasure getTreasure() {
        return treasure;
    }
}
