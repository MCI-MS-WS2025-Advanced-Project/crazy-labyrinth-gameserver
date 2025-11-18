package mci.dibse.crazylabyrinth.gameserver.service;

import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import mci.dibse.crazylabyrinth.gameserver.message.event.ServerInfoEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Service responsible for managing connection lifecycle events.
 * Handles connection establishment, disconnection, and associated cleanup.
 */
@Service
public class ConnectionLifecycleService {

    private static final Logger log = LoggerFactory.getLogger(ConnectionLifecycleService.class);

    private final SessionManager sessionManager;
    private final MessageService messageService;
    private final LobbyService lobbyService;
    private final String serverVersion;
    private final String protocolVersion;
    private final String motd;

    public ConnectionLifecycleService(SessionManager sessionManager,
                                     MessageService messageService,
                                     LobbyService lobbyService,
                                     @Value("${game.server.version}") String serverVersion,
                                     @Value("${game.server.protocol-version}") String protocolVersion,
                                     @Value("${game.server.motd}") String motd) {
        this.sessionManager = sessionManager;
        this.messageService = messageService;
        this.lobbyService = lobbyService;
        this.serverVersion = serverVersion;
        this.protocolVersion = protocolVersion;
        this.motd = motd;
    }

    /**
     * Handle a new connection establishment.
     * Sends server info to the newly connected client.
     *
     * @param sessionId the session ID of the new connection
     */
    public void handleConnectionEstablished(String sessionId) {
        log.info("Handling new connection for session: {}", sessionId);

        ServerInfoEvent serverInfo = new ServerInfoEvent(
                Instant.now().toString(),
                serverVersion,
                protocolVersion,
                motd
        );

        messageService.sendToSession(sessionId, serverInfo);
    }

    /**
     * Handle connection disconnection.
     * Performs cleanup of session and player data.
     *
     * @param sessionId the session ID that disconnected
     */
    public void handleDisconnection(String sessionId) {
        log.info("Handling disconnection for session: {}", sessionId);

        String playerId = sessionManager.getPlayerIdBySessionId(sessionId);
        sessionManager.removeSession(sessionId);

        if (playerId != null) {
            lobbyService.removePlayer(playerId);
            log.info("Cleaned up player {} after disconnection", playerId);
        }
    }
}

