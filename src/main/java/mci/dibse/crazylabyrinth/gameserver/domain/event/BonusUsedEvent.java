package mci.dibse.crazylabyrinth.gameserver.domain.event;

import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;

/**
 * Domain event indicating that a player has activated and used a bonus.
 * <p>
 * This event is published when a player uses one of their collected bonuses during gameplay.
 * After usage, the bonus is consumed and no longer available to the player.
 * </p>
 */
public class BonusUsedEvent extends DomainEvent {

    /**
     * The ID of the game in which the bonus was used.
     */
    private final String gameId;

    /**
     * The ID of the player who used the bonus.
     */
    private final String playerId;

    /**
     * The type of bonus that was used.
     */
    private final BonusType bonusType;

    /**
     * Constructs a BonusUsedEvent for the specified bonus usage.
     * @param gameId the ID of the game
     * @param playerId the ID of the player using the bonus
     * @param bonusType the type of bonus that was used
     */
    public BonusUsedEvent(String gameId, String playerId, BonusType bonusType) {
        super();
        this.gameId = gameId;
        this.playerId = playerId;
        this.bonusType = bonusType;
    }

    /**
     * Returns the ID of the game in which the bonus was used.
     * @return the game ID
     */
    public String getGameId() {
        return gameId;
    }

    /**
     * Returns the ID of the player who used the bonus.
     * @return the player ID
     */
    public String getPlayerId() {
        return playerId;
    }

    /**
     * Returns the type of bonus that was used.
     * @return the bonus type
     */
    public BonusType getBonusType() {
        return bonusType;
    }
}
