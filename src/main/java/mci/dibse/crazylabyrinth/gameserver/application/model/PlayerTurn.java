package mci.dibse.crazylabyrinth.gameserver.application.model;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Tile;

/**
 * Application model representing a player's turn information.
 * <p>
 * Contains information about the current active player including their ID, name,
 * the extra/spare tile available for interaction, and the turn time limit.
 * Passed from the application to presentation layer for client notification.
 * </p>
 */
public class PlayerTurn {

    /**
     * The unique identifier of the player whose turn it is.
     */
    private String playerId;

    /**
     * The display name of the player whose turn it is.
     */
    private String playerName;

    /**
     * The extra/spare tile available for the current turn.
     */
    private Tile extraTile;

    /**
     * The time limit for the current turn in seconds.
     */
    private Integer turnTimeLimitSeconds;

    /**
     * Constructs an empty PlayerTurn instance.
     */
    public PlayerTurn() {
    }

    /**
     * Constructs a PlayerTurn with the specified information.
     * @param playerId the ID of the player whose turn it is
     * @param playerName the name of the player whose turn it is
     * @param extraTile the extra tile available for this turn
     * @param turnTimeLimitSeconds the time limit for this turn in seconds
     */
    public PlayerTurn(String playerId, String playerName, Tile extraTile,
                      Integer turnTimeLimitSeconds) {
        this.playerId = playerId;
        this.playerName = playerName;
        this.extraTile = extraTile;
        this.turnTimeLimitSeconds = turnTimeLimitSeconds;
    }

    /**
     * Returns the ID of the player whose turn it is.
     * @return the player ID
     */
    public String getPlayerId() {
        return playerId;
    }

    /**
     * Sets the ID of the player whose turn it is.
     * @param playerId the player ID
     */
    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    /**
     * Returns the name of the player whose turn it is.
     * @return the player name
     */
    public String getPlayerName() {
        return playerName;
    }

    /**
     * Sets the name of the player whose turn it is.
     * @param playerName the player name
     */
    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    /**
     * Returns the extra tile available for this turn.
     * @return the extra tile
     */
    public Tile getExtraTile() {
        return extraTile;
    }

    /**
     * Sets the extra tile available for this turn.
     * @param extraTile the extra tile
     */
    public void setExtraTile(Tile extraTile) {
        this.extraTile = extraTile;
    }

    /**
     * Returns the time limit for this turn in seconds.
     * @return the turn time limit in seconds
     */
    public Integer getTurnTimeLimitSeconds() {
        return turnTimeLimitSeconds;
    }

    public void setTurnTimeLimitSeconds(Integer turnTimeLimitSeconds) {
        this.turnTimeLimitSeconds = turnTimeLimitSeconds;
    }
}
