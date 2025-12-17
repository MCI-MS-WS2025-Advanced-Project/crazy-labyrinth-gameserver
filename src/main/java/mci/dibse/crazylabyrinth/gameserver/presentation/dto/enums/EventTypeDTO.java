package mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums;

/**
 * Enumeration of all event types sent from the server to clients via WebSocket.
 * <p>
 * Used for polymorphic deserialization of JSON events to determine which
 * specific event class to instantiate.
 * </p>
 */
public enum EventTypeDTO {
    /**
     * Server information event sent to new clients.
     */
    SERVER_INFO,

    /**
     * Lobby state change event sent to all clients.
     */
    LOBBY_STATE,

    /**
     * Game started notification event sent to all clients.
     */
    GAME_STARTED,

    /**
     * Game state update event sent to all clients.
     */
    GAME_STATE_UPDATE,

    /**
     * Player turn notification event sent to all clients.
     */
    PLAYER_TURN,

    /**
     * Action error event sent to requesting client.
     */
    ACTION_ERROR,

    /**
     * Player disconnection event sent to all clients.
     */
    PLAYER_DISCONNECTED,

    /**
     * Achievement unlocked event sent to all clients.
     */
    ACHIEVEMENT_UNLOCKED,

    /**
     * Game over notification sent to all clients.
     */
    GAME_OVER,

    /**
     * Next treasure card event sent to specific player.
     */
    NEXT_TREASURE,

    /**
     * Connection acknowledgement sent to newly connected client.
     */
    CONNECT_ACK
}
