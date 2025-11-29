package mci.dibse.crazylabyrinth.gameserver.idea.infrastructure.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event.*;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.model.GameBoardDTO;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.model.PlayerStateDTO;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.model.TileDTO;
import mci.dibse.crazylabyrinth.gameserver.idea.application.service.NotificationService;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.Board;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.*;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.AchievementType;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.EventType;
import mci.dibse.crazylabyrinth.gameserver.idea.infrastructure.websocket.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class WebSocketNotificationService implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(WebSocketNotificationService.class);

    // REPLACED SimpMessagingTemplate with SessionManager + ObjectMapper
    private final SessionManager sessionManager;
    private final ObjectMapper objectMapper;

    public WebSocketNotificationService(SessionManager sessionManager, ObjectMapper objectMapper) {
        this.sessionManager = sessionManager;
        this.objectMapper = objectMapper;
    }

    // --- INTERFACE IMPLEMENTATION ---

    @Override
    public void notifyLobbyState(Game game) {
        LobbyStateEvent payload = new LobbyStateEvent();
        payload.setType(EventType.LOBBY_STATE);
        payload.setPlayers(mapPlayersToInfo(game.getPlayers()));

        broadcast(payload);
    }

    @Override
    public void notifyGameStarted(Game game) {
        GameStartedEvent payload = new GameStartedEvent();
        payload.setType(EventType.GAME_STARTED);
        payload.setInitialBoard(mapBoard(game.getBoard()));
        payload.setPlayers(mapPlayersToState(game.getPlayers()));

        broadcast(payload);
    }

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

    @Override
    public void notifyPlayerTurn(Player currentPlayer, Integer turnTimeLimitSeconds) {
        PlayerTurnEvent payload = new PlayerTurnEvent();
        payload.setType(EventType.PLAYER_TURN);
        payload.setPlayerId(currentPlayer.getId());
        payload.setTurnTimeLimitSeconds(turnTimeLimitSeconds);
        broadcast(payload);
    }

    @Override
    public void notifyNextTreasure(String playerId, Treasure treasure) {
        NextTreasureCardEvent payload = new NextTreasureCardEvent();
        payload.setType(EventType.NEXT_TREASURE);
        payload.setTreasure(treasure);

        sendToUser(playerId, payload);
    }

    @Override
    public void notifyAchievementUnlocked(String playerId, AchievementType achievementType) {
        AchievementUnlockedEvent payload = new AchievementUnlockedEvent();
        payload.setType(EventType.ACHIEVEMENT_UNLOCKED);
        payload.setPlayerId(playerId);
        payload.setAchievement(achievementType);

        broadcast(payload);
    }

    @Override
    public void notifyGameOver(Player winner, List<RankingEntry> ranking) {
        GameOverEvent payload = new GameOverEvent();
        payload.setType(EventType.GAME_OVER);
        payload.setWinnerId(winner.getId());
        payload.setRanking(ranking);
        broadcast(payload);
    }

    @Override
    public void notifyPlayerDisconnected(String playerId) {
        PlayerDisconnectedEvent payload = new PlayerDisconnectedEvent();
        payload.setType(EventType.PLAYER_DISCONNECTED);
        payload.setPlayerId(playerId);
    }

    @Override
    public void sendConnectAck(String playerId) {
        ConnectAckEvent payload = new ConnectAckEvent();
        payload.setType(EventType.CONNECT_ACK);
        payload.setPlayerId(playerId);

        sendToUser(playerId, payload);
    }

    private void broadcast(Object payload) {
        try {
            String json = objectMapper.writeValueAsString(payload);
            sessionManager.broadcast(json);
        } catch (Exception e) {
            log.error("Failed to broadcast message", e);
        }
    }

    private void sendToUser(String playerId, Object payload) {
        try {
            String json = objectMapper.writeValueAsString(payload);
            sessionManager.sendToPlayer(playerId, json);
        } catch (Exception e) {
            log.error("Failed to send private message", e);
        }
    }

    private List<PlayerInfo> mapPlayersToInfo(List<Player> players) {
        return players.stream().map(p -> {
            return new PlayerInfo(p.getId(), p.getName(), p.getColor(), p.isAdmin(), p.isReady());
        }).collect(Collectors.toList());
    }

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