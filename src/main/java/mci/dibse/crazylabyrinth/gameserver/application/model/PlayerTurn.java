package mci.dibse.crazylabyrinth.gameserver.application.model;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Tile;

/**
 * Data Transfer Object representing a player's turn information.
 * Used as a boundary between application and infrastructure layers.
 * Phase 3: Now uses domain Tile directly.
 */
public class PlayerTurn {

    private String playerId;
    private String playerName;
    private Tile extraTile;  // Domain Tile used directly
    private Integer turnTimeLimitSeconds;

    public PlayerTurn() {
    }

    public PlayerTurn(String playerId, String playerName, Tile extraTile,
                      Integer turnTimeLimitSeconds) {
        this.playerId = playerId;
        this.playerName = playerName;
        this.extraTile = extraTile;
        this.turnTimeLimitSeconds = turnTimeLimitSeconds;
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public Tile getExtraTile() {
        return extraTile;
    }

    public void setExtraTile(Tile extraTile) {
        this.extraTile = extraTile;
    }

    public Integer getTurnTimeLimitSeconds() {
        return turnTimeLimitSeconds;
    }

    public void setTurnTimeLimitSeconds(Integer turnTimeLimitSeconds) {
        this.turnTimeLimitSeconds = turnTimeLimitSeconds;
    }
}

