package mci.dibse.crazylabyrinth.gameserver.service;

import java.util.List;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerInfo;

/**
 * Service managing the game lobby and player connections.
 */
public interface LobbyService {

    /**
     * Add a player to the lobby.
     *
     * @param sessionId the session ID
     * @param username the username
     * @param existingPlayerId optional existing player ID for reconnection
     * @return the player ID, or null if adding failed
     */
    String addPlayer(String sessionId, String username, String existingPlayerId);

    /**
     * Remove a player from the lobby.
     *
     * @param playerId the player ID
     */
    void removePlayer(String playerId);

    /**
     * Get a player by ID.
     *
     * @param playerId the player ID
     * @return the player info, or null if not found
     */
    PlayerInfo getPlayer(String playerId);

    /**
     * Get all players in the lobby.
     *
     * @return list of all players
     */
    List<PlayerInfo> getAllPlayers();

    /**
     * Check if a player is an admin.
     *
     * @param playerId the player ID
     * @return true if admin, false otherwise
     */
    boolean isAdmin(String playerId);

    /**
     * Broadcast the current lobby state to all connected clients.
     */
    void broadcastLobbyState();

    /**
     * Clear all players from the lobby.
     */
    void clear();

    /**
     * Get the number of players in the lobby.
     *
     * @return the number of players
     */
    int getPlayerCount();
}
