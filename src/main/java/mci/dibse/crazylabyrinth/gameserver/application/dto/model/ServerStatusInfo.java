package mci.dibse.crazylabyrinth.gameserver.application.dto.model;

/**
 * Internal model for server status information.
 * <p>
 * This is the application layer's representation of server status data,
 * independent of external system DTOs. Part of the anti-corruption layer.
 * </p>
 * <p>
 * Addresses Issue #23: Missing Anti-Corruption Layer for External Systems
 * </p>
 */
public class ServerStatusInfo {

    private final int connectedPlayers;
    private final int maxPlayers;
    private final boolean gameInProgress;

    /**
     * Creates server status information.
     * @param connectedPlayers number of currently connected players
     * @param maxPlayers maximum number of players supported
     * @param gameInProgress whether a game is currently in progress
     */
    public ServerStatusInfo(int connectedPlayers, int maxPlayers, boolean gameInProgress) {
        this.connectedPlayers = connectedPlayers;
        this.maxPlayers = maxPlayers;
        this.gameInProgress = gameInProgress;
    }

    public int getConnectedPlayers() {
        return connectedPlayers;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public boolean isGameInProgress() {
        return gameInProgress;
    }
}

