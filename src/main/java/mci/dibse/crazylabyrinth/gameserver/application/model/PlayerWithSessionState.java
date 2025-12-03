package mci.dibse.crazylabyrinth.gameserver.application.model;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;

/**
 * Enriched player view that combines domain Player with session state.
 * Used as a boundary object between application and infrastructure layers.
 * This allows infrastructure to remain free of session state dependencies.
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

