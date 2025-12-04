package mci.dibse.crazylabyrinth.gameserver.application.model;

import mci.dibse.crazylabyrinth.gameserver.application.model.enums.PlayerControlStrategy;

/**
 * Represents the session state for a player.
 * Tracks whether the player is an admin, ready, and their control strategy.
 */
public class PlayerSessionState {
    private final String playerId;
    private boolean isAdmin;
    private boolean isReady;
    private PlayerControlStrategy controlStrategy;

    public PlayerSessionState(String playerId) {
        this.playerId = playerId;
        this.isAdmin = false;
        this.isReady = false;
        this.controlStrategy = PlayerControlStrategy.HUMAN;
    }

    public boolean isAdmin() {
        return isAdmin;
    }

    public void setAdmin(boolean admin) {
        this.isAdmin = admin;
    }

    public boolean isReady() {
        return isReady;
    }

    public void setReady(boolean ready) {
        this.isReady = ready;
    }

    public PlayerControlStrategy getControlStrategy() {
        return controlStrategy;
    }

    public void setControlStrategy(PlayerControlStrategy strategy) {
        this.controlStrategy = strategy;
    }

    public String getPlayerId() {
        return playerId;
    }
}