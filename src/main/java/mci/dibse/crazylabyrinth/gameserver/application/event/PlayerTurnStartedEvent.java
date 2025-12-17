package mci.dibse.crazylabyrinth.gameserver.application.event;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Tile;

/**
 * Application event published when a player's turn begins.
 * <p>
 * Contains information about the current player, the spare tile available for interaction,
 * and the time limit for the turn. Used to notify clients and coordinate turn infrastructure.
 * </p>
 */
public class PlayerTurnStartedEvent extends ApplicationEvent {

    /**
     * The ID of the player whose turn is starting.
     */
    private final String currentPlayerId;

    /**
     * The name of the player whose turn is starting.
     */
    private final String currentPlayerName;

    /**
     * The spare tile available for the current turn.
     */
    private final Tile spareTile;

    /**
     * The time limit for the turn in seconds.
     */
    private final Integer turnTimeLimitSeconds;

    /**
     * Constructs a PlayerTurnStartedEvent with information about the starting turn.
     * @param currentPlayerId the ID of the current player
     * @param currentPlayerName the name of the current player
     * @param spareTile the spare tile available for this turn
     * @param turnTimeLimitSeconds the time limit for this turn in seconds
     */
    public PlayerTurnStartedEvent(String currentPlayerId, String currentPlayerName,
                                  Tile spareTile, Integer turnTimeLimitSeconds) {
        super();
        this.currentPlayerId = currentPlayerId;
        this.currentPlayerName = currentPlayerName;
        this.spareTile = spareTile;
        this.turnTimeLimitSeconds = turnTimeLimitSeconds;
    }

    /**
     * Returns the ID of the current player.
     * @return the current player ID
     */
    public String getCurrentPlayerId() {
        return currentPlayerId;
    }

    /**
     * Returns the name of the current player.
     * @return the current player name
     */
    public String getCurrentPlayerName() {
        return currentPlayerName;
    }

    /**
     * Returns the spare tile available for this turn.
     * @return the spare tile
     */
    public Tile getSpareTile() {
        return spareTile;
    }

    /**
     * Returns the time limit for this turn in seconds.
     * @return the turn time limit in seconds
     */
    public Integer getTurnTimeLimitSeconds() {
        return turnTimeLimitSeconds;
    }
}
