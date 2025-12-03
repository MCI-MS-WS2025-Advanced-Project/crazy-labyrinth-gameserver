package mci.dibse.crazylabyrinth.gameserver.infrastructure.adapter;

import mci.dibse.crazylabyrinth.gameserver.application.port.ConnectionServicePort;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.websocket.SessionManager;
import org.springframework.stereotype.Component;

/**
 * Adapter that implements ConnectionService using WebSocket SessionManager.
 * Provides clean separation between application interface and infrastructure implementation.
 */
@Component
public class WebSocketConnectionServiceAdapter implements ConnectionServicePort {

    private final SessionManager sessionManager;

    public WebSocketConnectionServiceAdapter(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    /**
     * Forcefully closes the connection for the given player.
     * @param playerId The ID of the player to disconnect.
     * @param reason The reason for disconnection.
     */
    @Override
    public void closeConnection(String playerId, String reason) {
        sessionManager.closeConnection(playerId, reason);
    }
}

