package mci.dibse.crazylabyrinth.gameserver.domain.event;

/**
 * Domain event indicating that a turn has advanced to the next player.
 * <p>
 * This event is published when the game transitions from one player's turn to another player's turn.
 * </p>
 */
public class TurnAdvancedEvent extends DomainEvent {

    /**
     * The ID of the game in which the turn advanced.
     */
    private final String gameId;

    /**
     * The ID of the player whose turn just ended, or null if no previous player.
     */
    private final String previousPlayerId;

    /**
     * The ID of the player whose turn is now beginning.
     */
    private final String currentPlayerId;

    /**
     * Constructs a TurnAdvancedEvent for the specified game and players.
     * @param gameId the ID of the game
     * @param previousPlayerId the ID of the player whose turn ended
     * @param currentPlayerId the ID of the player whose turn is starting
     */
    public TurnAdvancedEvent(String gameId, String previousPlayerId, String currentPlayerId) {
        super();
        this.gameId = gameId;
        this.previousPlayerId = previousPlayerId;
        this.currentPlayerId = currentPlayerId;
    }

    /**
     * Returns the ID of the game in which the turn advanced.
     * @return the game ID
     */
    public String getGameId() {
        return gameId;
    }

    /**
     * Returns the ID of the player whose turn just ended.
     * @return the previous player ID, or null
     */
    public String getPreviousPlayerId() {
        return previousPlayerId;
    }

    /**
     * Returns the ID of the player whose turn is now active.
     * @return the current player ID
     */
    public String getCurrentPlayerId() {
        return currentPlayerId;
    }
}
