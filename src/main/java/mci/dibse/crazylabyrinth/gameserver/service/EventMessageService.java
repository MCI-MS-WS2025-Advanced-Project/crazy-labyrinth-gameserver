package mci.dibse.crazylabyrinth.gameserver.service;

import mci.dibse.crazylabyrinth.gameserver.message.event.Event;

/**
 * Service responsible for sending events to clients via WebSocket.
 */
public interface EventMessageService {

    /**
     * Send an event to a specific player (unicast).
     *
     * @param playerId the player ID
     * @param event the event to send
     */
    void sendToPlayer(String playerId, Event event);

    /**
     * Send an event to a specific session (unicast).
     *
     * @param sessionId the session ID
     * @param event the event to send
     */
    void sendToSession(String sessionId, Event event);

    /**
     * Broadcast an event to all connected clients.
     *
     * @param event the event to broadcast
     */
    void broadcast(Event event);
}

