package mci.dibse.crazylabyrinth.gameserver.application.model;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;

/**
 * Represents an enriched player view combining domain player data with session state.
 * Used as a boundary object between application and infrastructure layers.
 */
public class PlayerWithSessionState {
    private final Player player;
    private final boolean isAdmin;
    private final boolean isReady;

    public PlayerWithSessionState(Player player, boolean isAdmin, boolean isReady) {
        this.player = player;
        this.isAdmin = isAdmin;
        this.isReady = isReady;
    }

    public Player getPlayer() {
        return player;
    }

    public boolean isAdmin() {
        return isAdmin;
    }

    public boolean isReady() {
        return isReady;
    }
}
