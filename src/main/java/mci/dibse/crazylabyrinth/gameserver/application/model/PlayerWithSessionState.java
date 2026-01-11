package mci.dibse.crazylabyrinth.gameserver.application.model;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;

/**
 * Represents an enriched player view combining domain player data with session state.
 * Used as a boundary object between application and infrastructure layers.
 */
public class PlayerWithSessionState {
    private final Player player;
    private final boolean isAdmin;
    private final boolean isAiControlled;
    private final boolean isConnected;

    public PlayerWithSessionState(Player player, boolean isAdmin, boolean isAiControlled, boolean isConnected) {
        this.player = player;
        this.isAdmin = isAdmin;
        this.isAiControlled = isAiControlled;
        this.isConnected = isConnected;
    }

    public Player getPlayer() {
        return player;
    }

    public boolean isAdmin() {
        return isAdmin;
    }
    public boolean isAiControlled() {
        return isAiControlled;
    }

    public boolean isConnected() {
        return isConnected;
    }
}
