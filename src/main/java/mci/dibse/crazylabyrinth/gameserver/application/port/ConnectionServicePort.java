package mci.dibse.crazylabyrinth.gameserver.application.port;

/**
 * Defines abstract connection management operations.
 * Allows the Application Layer to control connections (e.g., kicking players)
 * without depending on specific transport mechanisms (WebSockets).
 */
public interface ConnectionServicePort {

    /**
     * Forcefully closes the connection for the given player.
     * Use this when a player is timed out or banned.
     *
     * @param playerId The ID of the player to disconnect.
     * @param reason   The reason for disconnection.
     */
    void closeConnection(String playerId, String reason);
}