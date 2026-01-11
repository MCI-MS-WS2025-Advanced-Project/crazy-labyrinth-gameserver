package mci.dibse.crazylabyrinth.gameserver.application.port;

/**
 * Application port defining the contract for connection timeout management.
 * <p>
 * Abstracts the infrastructure concern of managing connection timeouts.
 * Allows for different timeout implementations while keeping the application layer decoupled.
 * </p>
 */
public interface ConnectionTimeoutPort {

    /**
     * Starts a reconnection timeout for a disconnected player.
     * <p>
     * When the timeout expires, the player's reconnection token should be invalidated,
     * preventing them from rejoining the game.
     * </p>
     *
     * @param playerId the unique identifier of the disconnected player
     */
    void startReconnectTimeout(String playerId);

    /**
     * Cancels a pending reconnection timeout for a player.
     * <p>
     * Called when a player successfully reconnects before the timeout expires.
     * </p>
     *
     * @param playerId the unique identifier of the player
     */
    void cancelReconnectTimeout(String playerId);

    /**
     * Clears all pending timeouts.
     * <p>
     * Called during application lifecycle events like game reset.
     * </p>
     */
    void clearAllTimeouts();
}

