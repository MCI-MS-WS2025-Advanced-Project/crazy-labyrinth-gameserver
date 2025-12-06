package mci.dibse.crazylabyrinth.gameserver.infrastructure.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import mci.dibse.crazylabyrinth.gameserver.application.model.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.mapper.PresentationDTOMapper;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.event.LobbyStateEventDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.event.GameStartedEventDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.event.GameStateUpdateEventDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.event.PlayerTurnEventDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.event.AchievementUnlockedEventDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.event.GameOverEventDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.event.PlayerDisconnectedEventDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.event.NextTreasureCardEventDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.event.ConnectAckEventDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.event.ServerInfoEventDTO;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.AchievementType;
import mci.dibse.crazylabyrinth.gameserver.application.port.NotificationServicePort;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.connection.WebSocketConnectionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Adapter implementing NotificationServicePort using WebSocket for client communication.
 * <p>
 * Sends game events to connected players via WebSocket, transforming application layer
 * models to presentation layer DTOs. Handles JSON serialization and message delivery.
 * </p>
 * <p>
 * This is an infrastructure adapter - a concrete implementation of the application port.
 * Receives enriched application models from the application layer and transforms them
 * to presentation DTOs for client consumption.
 * </p>
 */
@Component
public class WebSocketNotificationServiceAdapter implements NotificationServicePort {

    /**
     * Logger for diagnostic and error messages.
     */
    private static final Logger log = LoggerFactory.getLogger(WebSocketNotificationServiceAdapter.class);

    /**
     * Manages WebSocket connections and handles message delivery to individual clients.
     */
    private final WebSocketConnectionManager connectionManager;

    /**
     * Serializes application objects to JSON for transmission over WebSocket.
     */
    private final ObjectMapper objectMapper;

    /**
     * Transforms application layer models to presentation layer DTOs.
     */
    private final PresentationDTOMapper presentationMapper;

    /**
     * The game server version, provided via configuration.
     */
    private final String serverVersion;

    /**
     * The client-server protocol version, provided via configuration.
     */
    private final String protocolVersion;

    /**
     * The message of the day, provided via configuration.
     */
    private final String motd;

    /**
     * Constructs a WebSocketNotificationServiceAdapter with required dependencies.
     * @param connectionManager manages WebSocket connections and message delivery
     * @param objectMapper serializes objects to JSON
     * @param presentationMapper transforms application models to presentation DTOs
     * @param serverVersion the game server version from configuration
     * @param protocolVersion the client-server protocol version from configuration
     * @param motd the message of the day from configuration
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
     * Receives enriched players from application layer (already contains session state).
     * @param players the list of enriched players
     */
    @Override
    public void notifyLobbyState(List<PlayerWithSessionState> players) {
        List<mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.PlayerInfoDTO> playerInfos = players.stream()
                .map(presentationMapper::toPresentation)
                .collect(Collectors.toList());

        LobbyStateEventDTO payload = new LobbyStateEventDTO(playerInfos);
        broadcast(payload);
    }

    /**
     * Broadcasts the game start event to all clients, including initial board and player states.
     * Receives enriched players from application layer (already contains session state).
     * @param gameState the initial game state DTO
     */
    @Override
    public void notifyGameStarted(GameState gameState) {
        GameStartedEventDTO payload = new GameStartedEventDTO(
                presentationMapper.toPresentation(gameState.getBoard()),
                presentationMapper.toPresentationPlayerStates(gameState.getPlayers())
        );
        broadcast(payload);
    }

    /**
     * Broadcasts the current game state update to all clients.
     * Receives enriched players from application layer (already contains session state).
     * @param gameState the current game state DTO
     */
    @Override
    public void notifyGameStateUpdate(GameState gameState) {
        GameStateUpdateEventDTO payload = new GameStateUpdateEventDTO(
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
    public void notifyPlayerTurn(PlayerTurn playerTurn) {
        PlayerTurnEventDTO payload = new PlayerTurnEventDTO(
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
        AchievementUnlockedEventDTO payload = new AchievementUnlockedEventDTO(
            playerId,
            achievementType  // Domain enum used directly
        );
        broadcast(payload);
    }

    /**
     * Broadcasts the game over event, including winner and ranking, to all clients.
     * @param winnerId the ID of the winning player (may be null if no winner)
     * @param ranking the final ranking of all players
     */
    @Override
    public void notifyGameOver(String winnerId, List<RankingEntry> ranking) {
        GameOverEventDTO payload = new GameOverEventDTO(
            winnerId,
            presentationMapper.toPresentationRankings(ranking)
        );
        broadcast(payload);
    }

    /**
     * Broadcasts a player disconnection event to all clients.
     * @param playerId the ID of the disconnected player
     */
    @Override
    public void notifyPlayerDisconnected(String playerId) {
        PlayerDisconnectedEventDTO payload = new PlayerDisconnectedEventDTO(playerId);
        broadcast(payload);
    }

    /**
     * Sends a notification of the next treasure card to a specific player.
     * @param playerId the ID of the player
     * @param treasure the next treasure card as DTO
     */
    @Override
    public void sendNextTreasure(String playerId, Treasure treasure) {
        NextTreasureCardEventDTO payload = new NextTreasureCardEventDTO(
            presentationMapper.toPresentation(treasure)
        );
        sendToUser(playerId, payload);
    }

    /**
     * Sends a connection acknowledgement to a specific player.
     * @param playerId the identifier token for the player's session
     * @param identifierToken the ID of the player to acknowledge
     */
    @Override
    public void sendConnectAck(String playerId, String identifierToken) {
        ConnectAckEventDTO payload = new ConnectAckEventDTO(identifierToken);
        sendToUser(playerId, payload);
    }

    /**
     * Sends server information to a specific player.
     * @param playerId the ID of the player to notify
     */
    @Override
    public void sendServerInfo(String playerId){
        ServerInfoEventDTO payload = new ServerInfoEventDTO(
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