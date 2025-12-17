package mci.dibse.crazylabyrinth.gameserver.domain.event;

import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;

/**
 * Domain event indicating that a player has collected a bonus from a tile.
 * <p>
 * This event is published when a player moves to a tile containing a bonus item.
 * The bonus is then available for the player to use in future turns.
 * </p>
 */
public class BonusCollectedEvent extends DomainEvent {

    /**
     * The ID of the game in which the bonus was collected.
     */
    private final String gameId;

    /**
     * The ID of the player who collected the bonus.
     */
    private final String playerId;

    /**
     * The type of bonus that was collected.
     */
    private final BonusType bonusType;

    /**
     * Constructs a BonusCollectedEvent for the specified bonus collection.
     * @param gameId the ID of the game
     * @param playerId the ID of the player collecting the bonus
     * @param bonusType the type of bonus that was collected
     */
    public BonusCollectedEvent(String gameId, String playerId, BonusType bonusType) {
        super();
        this.gameId = gameId;
        this.playerId = playerId;
        this.bonusType = bonusType;
    }

    /**
     * Returns the ID of the game in which the bonus was collected.
     * @return the game ID
     */
    public String getGameId() {
        return gameId;
    }

    /**
     * Returns the ID of the player who collected the bonus.
     * @return the player ID
     */
    public String getPlayerId() {
        return playerId;
    }

    /**
     * Returns the type of bonus that was collected.
     * @return the bonus type
     */
    public BonusType getBonusType() {
        return bonusType;
    }
}
