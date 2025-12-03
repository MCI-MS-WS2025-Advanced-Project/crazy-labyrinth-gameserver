package mci.dibse.crazylabyrinth.gameserver.infrastructure.adapter;

import mci.dibse.crazylabyrinth.gameserver.application.port.ConnectionServicePort;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.connection.WebSocketConnectionManager;
import org.springframework.stereotype.Component;

/**
 * Adapter implementing the ConnectionServicePort using WebSocket connection management.
 * <p>
 * Provides clean separation between the application layer's port interface and the
 * infrastructure layer's implementation details. Delegates all connection operations
 * to the WebSocketConnectionManager.
 * </p>
 * <p>
 * This is an infrastructure adapter - a concrete implementation of the application port.
 * </p>
 */
@Component
public class WebSocketConnectionServiceAdapter implements ConnectionServicePort {

    /**
     * Manages WebSocket connections and player-session associations.
     */
    private final WebSocketConnectionManager connectionManager;

    /**
     * Constructs the adapter with the required connection manager dependency.
     * @param connectionManager the manager for WebSocket connections
     */
    public WebSocketConnectionServiceAdapter(WebSocketConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    /**
     * Forcefully closes the WebSocket connection for a specific player.
     * <p>
     * Used when the application needs to disconnect a player (e.g., due to timeout or rule violation).
     * </p>
     * @param playerId the ID of the player whose connection should be closed
     * @param reason the reason for closing the connection, included in the close message
     */
    @Override
    public void closeConnection(String playerId, String reason) {
        connectionManager.closeConnection(playerId, reason);
    }
}

