package mci.dibse.crazylabyrinth.gameserver.service;

/**
 * Service responsible for managing connection lifecycle events.
 * Handles connection establishment, disconnection, and associated cleanup.
 */
public interface ConnectionLifecycleService {

    /**
     * Handle a new connection establishment.
     * Sends server info to the newly connected client.
     *
     * @param sessionId the session ID of the new connection
     */
    void handleConnectionEstablished(String sessionId);

    /**
     * Handle connection disconnection.
     * Performs cleanup of session and player data.
     *
     * @param sessionId the session ID that disconnected
     */
    void handleDisconnection(String sessionId);
}

