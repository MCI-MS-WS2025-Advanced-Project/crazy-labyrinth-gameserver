package mci.dibse.crazylabyrinth.gameserver.infrastructure.websocket;

import mci.dibse.crazylabyrinth.gameserver.application.service.ConnectionService;
import org.springframework.stereotype.Component;

/**
 * Adapter that implements ConnectionService using WebSocket SessionManager.
 * Provides clean separation between application interface and infrastructure implementation.
 */
@Component
public class WebSocketConnectionService implements ConnectionService {

    private final SessionManager sessionManager;

    public WebSocketConnectionService(SessionManager sessionManager) {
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

