package mci.dibse.crazylabyrinth.gameserver.application.dto.model;

/**
 * Data Transfer Object representing a player's turn information.
 * Used as a boundary between application and infrastructure layers.
 */
public class PlayerTurnDTO {

    private String playerId;
    private String playerName;
    private TileDTO extraTile;
    private Integer turnTimeLimitSeconds;

    public PlayerTurnDTO() {
    }

    public PlayerTurnDTO(String playerId, String playerName, TileDTO extraTile,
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

    public TileDTO getExtraTile() {
        return extraTile;
    }

    public void setExtraTile(TileDTO extraTile) {
        this.extraTile = extraTile;
    }

    public Integer getTurnTimeLimitSeconds() {
        return turnTimeLimitSeconds;
    }

    public void setTurnTimeLimitSeconds(Integer turnTimeLimitSeconds) {
        this.turnTimeLimitSeconds = turnTimeLimitSeconds;
    }
}

