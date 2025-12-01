package mci.dibse.crazylabyrinth.gameserver.infrastructure.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import mci.dibse.crazylabyrinth.gameserver.application.dto.message.event.*;
import mci.dibse.crazylabyrinth.gameserver.application.dto.model.*;
import mci.dibse.crazylabyrinth.gameserver.application.service.NotificationService;
import mci.dibse.crazylabyrinth.gameserver.shared.model.*;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.AchievementType;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.EventType;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.websocket.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Implementation of NotificationService that sends game events to clients via WebSocket.
 * Uses SessionManager for session handling and ObjectMapper for JSON serialization.
 */
@Service
public class WebSocketNotificationService implements NotificationService {

    /** Logger for logging error and debug messages. */
    private static final Logger log = LoggerFactory.getLogger(WebSocketNotificationService.class);

    /** Manages WebSocket sessions and message delivery to clients. */
    private final SessionManager sessionManager;

    /** Serializes objects to JSON for WebSocket transmission. */
    private final ObjectMapper objectMapper;

    /** The current version of the game server. */
    private final String serverVersion;

    /** The protocol version used for client-server communication. */
    private final String protocolVersion;

    /** The message of the day displayed to clients.*/
    private final String motd;

    /**
     * Constructs a WebSocketNotificationService with required dependencies.
     * @param sessionManager the session manager for WebSocket connections
     * @param objectMapper the object mapper for JSON serialization
     * @param serverVersion the server version
     * @param protocolVersion the protocol version
     * @param motd the message of the day
     */
    public WebSocketNotificationService(
            SessionManager sessionManager,
            ObjectMapper objectMapper,
            @Value("${game.server.version:1.0.0}") String serverVersion,
            @Value("${game.server.protocol-version:1.0.0}") String protocolVersion,
            @Value("${game.server.motd:Welcome!}") String motd) {
        this.sessionManager = sessionManager;
        this.objectMapper = objectMapper;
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
        LobbyStateEvent payload = new LobbyStateEvent();
        payload.setType(EventType.LOBBY_STATE);
        payload.setPlayers(players);
        broadcast(payload);
    }

    /**
     * Broadcasts the game start event to all clients, including initial board and player states.
     * @param gameState the initial game state DTO
     */
    @Override
    public void notifyGameStarted(GameStateDTO gameState) {
        GameStartedEvent payload = new GameStartedEvent();
        payload.setType(EventType.GAME_STARTED);
        payload.setInitialBoard(gameState.getBoard());
        payload.setPlayers(gameState.getPlayers());
        broadcast(payload);
    }

    /**
     * Broadcasts the current game state update to all clients.
     * @param gameState the current game state DTO
     */
    @Override
    public void notifyGameStateUpdate(GameStateDTO gameState) {
        GameStateUpdateEvent payload = new GameStateUpdateEvent();
        payload.setType(EventType.GAME_STATE_UPDATE);
        payload.setBoard(gameState.getBoard());
        payload.setPlayers(gameState.getPlayers());
        payload.setCurrentPlayerId(gameState.getCurrentPlayerId());
        payload.setCurrentTurnState(mapTurnState(gameState.getCurrentTurnState()));
        broadcast(payload);
    }

    /**
     * Broadcasts the current player's turn and time limit to all clients.
     * @param playerTurn the player turn information DTO
     */
    @Override
    public void notifyPlayerTurn(PlayerTurnDTO playerTurn) {
        PlayerTurnEvent payload = new PlayerTurnEvent();
        payload.setType(EventType.PLAYER_TURN);
        payload.setPlayerId(playerTurn.getPlayerId());
        payload.setExtraTile(playerTurn.getExtraTile());
        payload.setTurnTimeLimitSeconds(playerTurn.getTurnTimeLimitSeconds());
        broadcast(payload);
    }

    /**
     * Broadcasts an achievement unlocked event for a player to all clients.
     * @param playerId the ID of the player
     * @param achievementType the type of achievement unlocked
     */
    @Override
    public void notifyAchievementUnlocked(String playerId, AchievementType achievementType) {
        AchievementUnlockedEvent payload = new AchievementUnlockedEvent();
        payload.setType(EventType.ACHIEVEMENT_UNLOCKED);
        payload.setPlayerId(playerId);
        payload.setAchievement(achievementType);
        broadcast(payload);
    }

    /**
     * Broadcasts the game over event, including winner and ranking, to all clients.
     * @param gameOver the game over information DTO
     */
    @Override
    public void notifyGameOver(GameOverDTO gameOver) {
        GameOverEvent payload = new GameOverEvent();
        payload.setType(EventType.GAME_OVER);
        payload.setWinnerId(gameOver.getWinnerId());
        payload.setRanking(gameOver.getRanking());
        broadcast(payload);
    }

    /**
     * Broadcasts a player disconnection event to all clients.
     * @param playerId the ID of the disconnected player
     */
    @Override
    public void notifyPlayerDisconnected(String playerId) {
        PlayerDisconnectedEvent payload = new PlayerDisconnectedEvent();
        payload.setType(EventType.PLAYER_DISCONNECTED);
        payload.setPlayerId(playerId);
        broadcast(payload);
    }

    /**
     * Sends the next treasure card notification to a specific player.
     * @param playerId the ID of the player
     * @param treasure the next treasure card
     */
    @Override
    public void sendNextTreasure(String playerId, Treasure treasure) {
        NextTreasureCardEvent payload = new NextTreasureCardEvent();
        payload.setType(EventType.NEXT_TREASURE);
        payload.setTreasure(treasure);
        sendToUser(playerId, payload);
    }

    /**
     * Sends a connection acknowledgement to a specific player.
     * @param playerId the ID of the player to acknowledge
     */
    @Override
    public void sendConnectAck(String playerId) {
        ConnectAckEvent payload = new ConnectAckEvent();
        payload.setType(EventType.CONNECT_ACK);
        payload.setPlayerId(playerId);
        sendToUser(playerId, payload);
    }

    /**
     * Sends server information to a specific player.
     * @param playerId the ID of the player to notify
     */
    @Override
    public void sendServerInfo(String playerId){
        ServerInfoEvent payload = new ServerInfoEvent();
        payload.setType(EventType.SERVER_INFO);
        payload.setServerVersion(serverVersion);
        payload.setProtocolVersion(protocolVersion);
        payload.setMotd(motd);
        payload.setServerTime(java.time.Instant.now().toString());
        sendToUser(playerId, payload);
    }

    /**
     * Serializes and broadcasts a payload to all connected clients.
     * @param payload the event payload to broadcast
     */
    private void broadcast(Object payload) {
        try {
            String json = objectMapper.writeValueAsString(payload);
            sessionManager.broadcast(json);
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
            sessionManager.sendToPlayer(playerId, json);
        } catch (Exception e) {
            log.error("Failed to send private message", e);
        }
    }

    /**
     * Maps TurnState string to shared TurnState for DTOs.
     * @param turnStateStr the turn state as string
     * @return the corresponding shared turn state
     */
    private mci.dibse.crazylabyrinth.gameserver.shared.model.enums.TurnState mapTurnState(String turnStateStr) {
        return mci.dibse.crazylabyrinth.gameserver.shared.model.enums.TurnState.valueOf(turnStateStr);
    }
}