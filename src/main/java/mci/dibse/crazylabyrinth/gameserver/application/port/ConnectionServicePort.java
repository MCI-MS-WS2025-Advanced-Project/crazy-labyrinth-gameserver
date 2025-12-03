package mci.dibse.crazylabyrinth.gameserver.application.port;

/**
 * Application port defining the contract for player connection management.
 * <p>
 * Abstracts the infrastructure concern of managing WebSocket and network connections.
 * Allows for different connection implementations while keeping the application layer decoupled.
 * </p>
 */
public interface ConnectionServicePort {

    /**
     * Forcefully closes the connection for a specific player.
     * <p>
     * Used when the application needs to disconnect a player due to timeout,
     * rule violations, or other game-related reasons.
     * </p>
     * @param playerId the unique identifier of the player to disconnect
     * @param reason a message explaining why the connection is being closed
     */
    void closeConnection(String playerId, String reason);
}