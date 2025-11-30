package mci.dibse.crazylabyrinth.gameserver.infrastructure.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import mci.dibse.crazylabyrinth.gameserver.application.dto.message.event.*;
import mci.dibse.crazylabyrinth.gameserver.application.dto.message.event.*;
import mci.dibse.crazylabyrinth.gameserver.application.dto.model.GameBoardDTO;
import mci.dibse.crazylabyrinth.gameserver.application.dto.model.PlayerStateDTO;
import mci.dibse.crazylabyrinth.gameserver.application.dto.model.TileDTO;
import mci.dibse.crazylabyrinth.gameserver.application.service.NotificationService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Board;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.shared.model.*;
import mci.dibse.crazylabyrinth.gameserver.shared.model.*;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.AchievementType;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.EventType;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.websocket.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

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
     * @param game the current game lobby
     */
    @Override
    public void notifyLobbyState(Game game) {
        LobbyStateEvent payload = new LobbyStateEvent();
        payload.setType(EventType.LOBBY_STATE);
        payload.setPlayers(mapPlayersToInfo(game.getPlayers()));
        broadcast(payload);
    }

    /**
     * Broadcasts the game start event to all clients, including initial board and player states.
     * @param game the game instance that has started
     */
    @Override
    public void notifyGameStarted(Game game) {
        GameStartedEvent payload = new GameStartedEvent();
        payload.setType(EventType.GAME_STARTED);
        payload.setInitialBoard(mapBoard(game.getBoard()));
        payload.setPlayers(mapPlayersToState(game.getPlayers()));
        broadcast(payload);
    }

    /**
     * Broadcasts the current game state update to all clients.
     * @param game the current game instance
     */
    @Override
    public void notifyGameStateUpdate(Game game) {
        GameStateUpdateEvent payload = new GameStateUpdateEvent();
        payload.setType(EventType.GAME_STATE_UPDATE);
        payload.setBoard(mapBoard(game.getBoard()));
        payload.setPlayers(mapPlayersToState(game.getPlayers()));
        payload.setCurrentPlayerId(game.getCurrentPlayer().getId());
        payload.setCurrentTurnState(game.getTurnState());
        broadcast(payload);
    }

    /**
     * Broadcasts the current player's turn and time limit to all clients.
     * @param currentPlayer the player whose turn it is
     * @param extraTile the extra tile that the player can push
     * @param turnTimeLimitSeconds the time limit for the turn in seconds
     */
    @Override
    public void notifyPlayerTurn(Player currentPlayer, Tile extraTile, Integer turnTimeLimitSeconds) {
        PlayerTurnEvent payload = new PlayerTurnEvent();
        payload.setType(EventType.PLAYER_TURN);
        payload.setPlayerId(currentPlayer.getId());
        payload.setExtraTile(mapTile(extraTile));
        payload.setTurnTimeLimitSeconds(turnTimeLimitSeconds);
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
     * @param winner the winning player
     * @param ranking the final ranking of all players
     */
    @Override
    public void notifyGameOver(Player winner, List<RankingEntry> ranking) {
        GameOverEvent payload = new GameOverEvent();
        payload.setType(EventType.GAME_OVER);
        payload.setWinnerId(winner.getId());
        payload.setRanking(ranking);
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
     * Maps a list of Player domain objects to PlayerInfo DTOs for lobby state events.
     * @param players the list of Player domain objects
     * @return a list of PlayerInfo DTOs
     */
    private List<PlayerInfo> mapPlayersToInfo(List<Player> players) {
        return players.stream().map(p ->
            new PlayerInfo(p.getId(), p.getName(), p.getColor(), p.isAdmin(), p.isReady())
        ).collect(Collectors.toList());
    }

    /**
     * Maps a list of Player domain objects to PlayerStateDTOs for game state events.
     * @param players the list of Player domain objects
     * @return a list of PlayerStateDTOs
     */
    private List<PlayerStateDTO> mapPlayersToState(List<Player> players) {
        return players.stream().map(p -> {
            PlayerStateDTO state = new PlayerStateDTO();
            state.setId(p.getId());
            state.setName(p.getName());
            state.setColor(p.getColor());
            state.setAdmin(p.isAdmin());
            state.setReady(p.isReady());
            state.setCurrentPosition(p.getCurrentPosition());
            state.setHomePosition(p.getHomePosition());
            state.setTreasuresFound(new ArrayList<>(p.getTreasuresFound()));
            state.setCurrentTreasure(p.getCurrentTarget());
            state.setRemainingTreasureCount(p.getTreasureDeck().size());
            state.setAvailableBonuses(new ArrayList<>(p.getAvailableBonuses()));
            state.setAchievements(new ArrayList<>(p.getAchievements()));
            return state;
        }).collect(Collectors.toList());
    }

    /**
     * Maps a Board domain object to a GameBoardDTO for event payloads.
     * @param board the Board domain object
     * @return the mapped GameBoardDTO
     */
    private GameBoardDTO mapBoard(Board board) {
        GameBoardDTO gb = new GameBoardDTO();
        gb.setRows(board.getRows());
        gb.setCols(board.getCols());
        TileDTO[][] grid = new TileDTO[board.getRows()][board.getCols()];
        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {
                Tile domainTile = board.getTileAt(new Coordinates(c, r));
                grid[r][c] = mapTile(domainTile);
            }
        }
        gb.setTiles(grid);
        if (board.getLastPush() != null) {
            PushActionInfo pushInfo = new PushActionInfo(
                    board.getLastPush().getRowOrColIndex(),
                    board.getLastPush().getDirection()
            );
            gb.setLastPush(pushInfo);
        }
        if (board.getSpareTile() != null) {
            gb.setSpareTile(mapTile(board.getSpareTile()));
        }
        return gb;
    }

    /**
     * Maps a Tile domain object to a TileDTO for event payloads.
     * @param domainTile the Tile domain object
     * @return the mapped TileDTO
     */
    private TileDTO mapTile(Tile domainTile) {
        return new TileDTO(
                domainTile.getShape(),
                domainTile.isFixed(),
                domainTile.getTreasure(),
                domainTile.getBonus(),
                domainTile.getEntrances()
        );
    }
}