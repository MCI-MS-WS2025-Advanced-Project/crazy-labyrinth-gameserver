package mci.dibse.crazylabyrinth.gameserver.infrastructure.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.mapper.PresentationDTOMapper;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.event.LobbyStateEvent;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.event.GameStartedEvent;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.event.GameStateUpdateEvent;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.event.PlayerTurnEvent;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.event.AchievementUnlockedEvent;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.event.GameOverEvent;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.event.PlayerDisconnectedEvent;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.event.NextTreasureCardEvent;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.event.ConnectAckEvent;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.event.ServerInfoEvent;
import mci.dibse.crazylabyrinth.gameserver.application.dto.model.GameStateDTO;
import mci.dibse.crazylabyrinth.gameserver.application.dto.model.PlayerTurnDTO;
import mci.dibse.crazylabyrinth.gameserver.application.dto.model.GameOverDTO;
import mci.dibse.crazylabyrinth.gameserver.application.port.NotificationServicePort;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.application.dto.PlayerInfo;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.AchievementType;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.connection.WebSocketConnectionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Implementation of NotificationService that sends game events to clients via WebSocket.
 * Uses WebSocketConnectionManager for session handling and ObjectMapper for JSON serialization.
 * Transforms application DTOs to presentation DTOs using PresentationDTOMapper.
 */
@Component
public class WebSocketNotificationServiceAdapter implements NotificationServicePort {

    /** Logger for logging error and debug messages. */
    private static final Logger log = LoggerFactory.getLogger(WebSocketNotificationServiceAdapter.class);

    /** Manages WebSocket connections and message delivery to clients. */
    private final WebSocketConnectionManager connectionManager;

    /** Serializes objects to JSON for WebSocket transmission. */
    private final ObjectMapper objectMapper;

    /** Mapper for transforming application DTOs to presentation DTOs. */
    private final PresentationDTOMapper presentationMapper;

    /** The current version of the game server. */
    private final String serverVersion;

    /** The protocol version used for client-server communication. */
    private final String protocolVersion;

    /** The message of the day displayed to clients.*/
    private final String motd;

    /**
     * Constructs a WebSocketNotificationService with required dependencies.
     * @param connectionManager the connection manager for WebSocket connections
     * @param objectMapper the object mapper for JSON serialization
     * @param presentationMapper mapper for application to presentation DTOs
     * @param serverVersion the server version
     * @param protocolVersion the protocol version
     * @param motd the message of the day
     */
    public WebSocketNotificationServiceAdapter(
            WebSocketConnectionManager connectionManager,
            ObjectMapper objectMapper,
            PresentationDTOMapper presentationMapper,
            @Value("${game.server.version}") String serverVersion,
            @Value("${game.server.protocol-version}") String protocolVersion,
            @Value("${game.server.motd}") String motd) {
        this.connectionManager = connectionManager;
        this.objectMapper = objectMapper;
        this.presentationMapper = presentationMapper;
        this.serverVersion = serverVersion;
        this.protocolVersion = protocolVersion;
        this.motd = motd;
    }

    /**
     * Broadcasts the current lobby state to all connected clients.
     * @param players the list of player information
     */
    @Override
    public void notifyLobbyState(List<PlayerInfo> players) {
        LobbyStateEvent payload = new LobbyStateEvent(
            presentationMapper.toPresentation(players)
        );
        broadcast(payload);
    }

    /**
     * Broadcasts the game start event to all clients, including initial board and player states.
     * @param gameState the initial game state DTO
     */
    @Override
    public void notifyGameStarted(GameStateDTO gameState) {
        GameStartedEvent payload = new GameStartedEvent(
            presentationMapper.toPresentation(gameState.getBoard()),
            presentationMapper.toPresentationPlayerStates(gameState.getPlayers())
        );
        broadcast(payload);
    }

    /**
     * Broadcasts the current game state update to all clients.
     * @param gameState the current game state DTO
     */
    @Override
    public void notifyGameStateUpdate(GameStateDTO gameState) {
        GameStateUpdateEvent payload = new GameStateUpdateEvent(
            presentationMapper.toPresentation(gameState.getBoard()),
            presentationMapper.toPresentationPlayerStates(gameState.getPlayers()),
            gameState.getCurrentPlayerId(),
            gameState.getCurrentTurnState()
        );
        broadcast(payload);
    }

    /**
     * Broadcasts the current player's turn and time limit to all clients.
     * @param playerTurn the player turn information DTO
     */
    @Override
    public void notifyPlayerTurn(PlayerTurnDTO playerTurn) {
        PlayerTurnEvent payload = new PlayerTurnEvent(
            playerTurn.getPlayerId(),
            presentationMapper.toPresentation(playerTurn.getExtraTile()),
            playerTurn.getTurnTimeLimitSeconds()
        );
        broadcast(payload);
    }

    /**
     * Broadcasts an achievement unlocked event for a player to all clients.
     * @param playerId the ID of the player
     * @param achievementType the type of achievement unlocked
     */
    @Override
    public void notifyAchievementUnlocked(String playerId, AchievementType achievementType) {
        AchievementUnlockedEvent payload = new AchievementUnlockedEvent(
            playerId,
            mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.AchievementType.valueOf(achievementType.name())
        );
        broadcast(payload);
    }

    /**
     * Broadcasts the game over event, including winner and ranking, to all clients.
     * @param gameOver the game over information DTO
     */
    @Override
    public void notifyGameOver(GameOverDTO gameOver) {
        GameOverEvent payload = new GameOverEvent(
            gameOver.getWinnerId(),
            presentationMapper.toPresentationRankings(gameOver.getRanking())
        );
        broadcast(payload);
    }

    /**
     * Broadcasts a player disconnection event to all clients.
     * @param playerId the ID of the disconnected player
     */
    @Override
    public void notifyPlayerDisconnected(String playerId) {
        PlayerDisconnectedEvent payload = new PlayerDisconnectedEvent(playerId);
        broadcast(payload);
    }

    /**
     * Sends the next treasure card notification to a specific player.
     * @param playerId the ID of the player
     * @param treasure the next treasure card
     */
    @Override
    public void sendNextTreasure(String playerId, Treasure treasure) {
        NextTreasureCardEvent payload = new NextTreasureCardEvent(
            presentationMapper.toPresentation(treasure)
        );
        sendToUser(playerId, payload);
    }

    /**
     * Sends a connection acknowledgement to a specific player.
     * @param playerId the ID of the player to acknowledge
     */
    @Override
    public void sendConnectAck(String playerId) {
        ConnectAckEvent payload = new ConnectAckEvent(playerId);
        sendToUser(playerId, payload);
    }

    /**
     * Sends server information to a specific player.
     * @param playerId the ID of the player to notify
     */
    @Override
    public void sendServerInfo(String playerId){
        ServerInfoEvent payload = new ServerInfoEvent(
            java.time.Instant.now().toString(),
            serverVersion,
            protocolVersion,
            motd
        );
        sendToUser(playerId, payload);
    }

    /**
     * Serializes and broadcasts a payload to all connected clients.
     * @param payload the event payload to broadcast
     */
    private void broadcast(Object payload) {
        try {
            String json = objectMapper.writeValueAsString(payload);
            connectionManager.broadcast(json);
        } catch (Exception e) {
            log.error("Failed to broadcast message", e);
        }
    }

    /**
     * Serializes and sends a payload to a specific player.
     * @param playerId the ID of the player
     * @param payload the event payload to send
     */
    private void sendToUser(String playerId, Object payload) {
        try {
            String json = objectMapper.writeValueAsString(payload);
            connectionManager.sendToPlayer(playerId, json);
        } catch (Exception e) {
            log.error("Failed to send private message", e);
        }
    }

}