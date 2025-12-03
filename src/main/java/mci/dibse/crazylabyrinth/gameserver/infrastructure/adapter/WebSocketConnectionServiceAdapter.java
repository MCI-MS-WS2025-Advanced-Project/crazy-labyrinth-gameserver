package mci.dibse.crazylabyrinth.gameserver.infrastructure.adapter;

import mci.dibse.crazylabyrinth.gameserver.application.port.ConnectionServicePort;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.connection.WebSocketConnectionManager;
import org.springframework.stereotype.Component;

/**
 * Adapter that implements ConnectionService using WebSocket connection management.
 * Provides clean separation between application interface and infrastructure implementation.
 */
@Component
public class WebSocketConnectionServiceAdapter implements ConnectionServicePort {

    private final WebSocketConnectionManager connectionManager;

    public WebSocketConnectionServiceAdapter(WebSocketConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    /**
     * Forcefully closes the connection for the given player.
     * @param playerId The ID of the player to disconnect.
     * @param reason The reason for disconnection.
     */
    @Override
    public void closeConnection(String playerId, String reason) {
        connectionManager.closeConnection(playerId, reason);
    }
}

