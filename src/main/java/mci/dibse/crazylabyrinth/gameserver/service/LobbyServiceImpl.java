package mci.dibse.crazylabyrinth.gameserver.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import mci.dibse.crazylabyrinth.gameserver.message.event.ConnectAckEvent;
import mci.dibse.crazylabyrinth.gameserver.message.event.LobbyStateEvent;
import mci.dibse.crazylabyrinth.gameserver.message.event.PlayerDisconnectedEvent;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerInfo;
import mci.dibse.crazylabyrinth.gameserver.model.enums.PlayerColor;
import mci.dibse.crazylabyrinth.gameserver.websocket.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Implementation of LobbyService managing the game lobby and player connections.
 */
@Service
public class LobbyServiceImpl implements LobbyService {

    private static final Logger log = LoggerFactory.getLogger(LobbyServiceImpl.class);

    private static final int MAX_USERNAME_LENGTH = 100;
    private static final String USERNAME_PATTERN = "^[a-zA-Z0-9_-]+$";

    private final SessionManager sessionManager;
    private final EventMessageService messageService;
    private final GameService gameService;
    private final int maxPlayers;

    public LobbyServiceImpl(
            SessionManager sessionManager,
            EventMessageService messageService,
            GameService gameService,
            @Value("${game.lobby.max-players:4}") int maxPlayers) {
        this.sessionManager = sessionManager;
        this.messageService = messageService;
        this.gameService = gameService;
        this.maxPlayers = maxPlayers;
    }

    private final Map<String, PlayerInfo> players = new ConcurrentHashMap<>();
    private final PlayerColor[] availableColors = {
        PlayerColor.RED, PlayerColor.BLUE, PlayerColor.GREEN, PlayerColor.YELLOW
    };

    @Override
    public String addPlayer(String sessionId, String username, String existingPlayerId) {
        // Validate game not in progress
        if (gameService.isGameInProgress()) {
            log.warn("Cannot add player - game already in progress");
            return null;
        }

        // Validate username not null or empty
        if (username == null || username.trim().isEmpty()) {
            log.warn("Cannot add player - username is null or empty");
            return null;
        }

        // Validate username length
        if (username.length() > MAX_USERNAME_LENGTH) {
            log.warn("Cannot add player - username exceeds max length of {}", MAX_USERNAME_LENGTH);
            return null;
        }

        // Validate username format (alphanumeric, underscores, hyphens only)
        if (!username.matches(USERNAME_PATTERN)) {
            log.warn("Cannot add player - username contains invalid characters: {}", username);
            return null;
        }

        // Check for duplicate username (but allow if reconnecting as the same player)
        boolean usernameExists =
                players.values().stream()
                        .anyMatch(
                                p ->
                                        p.getName().equals(username)
                                                && (!p.getId().equals(existingPlayerId)));
        if (usernameExists) {
            log.warn("Cannot add player - username already exists: {}", username);
            return null;
        }

        // Check if this session already has a player
        String existingPlayerForSession = sessionManager.getPlayerIdBySessionId(sessionId);
        if (existingPlayerForSession != null) {
            log.warn(
                    "Cannot add player - session {} already has player {}",
                    sessionId,
                    existingPlayerForSession);
            return null;
        }

        String playerId;

        // Check if reconnecting with existing player ID
        if (existingPlayerId != null
                && !existingPlayerId.trim().isEmpty()
                && players.containsKey(existingPlayerId)) {
            playerId = existingPlayerId;
            PlayerInfo player = players.get(playerId);
            player.setReady(true);
            log.info("Player {} reconnected as {}", username, playerId);
        } else {
            if (players.size() >= maxPlayers) {
                log.warn("Lobby is full, cannot add player {}", username);
                return null;
            }

            playerId = UUID.randomUUID().toString();
            PlayerInfo player = new PlayerInfo();
            player.setId(playerId);
            player.setName(username);
            player.setColor(assignColor());
            player.setAdmin(players.isEmpty()); // First player is admin
            player.setReady(true);

            players.put(playerId, player);
            log.info("Player {} added to lobby with ID {}", username, playerId);
        }

        sessionManager.associatePlayerWithSession(playerId, sessionId);

        // Send acknowledgment to the connecting player
        messageService.sendEventToSession(sessionId, new ConnectAckEvent(playerId));

        broadcastLobbyState();

        return playerId;
    }

    @Override
    public void removePlayer(String playerId) {
        PlayerInfo removed = players.remove(playerId);
        if (removed != null) {
            log.info("Player {} removed from lobby", removed.getName());

            messageService.broadcastEvent(new PlayerDisconnectedEvent(playerId));

            if (removed.isAdmin() && !players.isEmpty()) {
                PlayerInfo newAdmin = players.values().iterator().next();
                newAdmin.setAdmin(true);
            }

            if (players.isEmpty()) {
                log.info("Last player left, resetting game");
                gameService.endGame();
            }

            broadcastLobbyState();
        }
    }

    @Override
    public PlayerInfo getPlayer(String playerId) {
        if (playerId == null) {
            return null;
        }
        return players.get(playerId);
    }

    @Override
    public List<PlayerInfo> getAllPlayers() {
        return new ArrayList<>(players.values());
    }

    @Override
    public boolean isAdmin(String playerId) {
        if (playerId == null) {
            return false;
        }
        PlayerInfo player = players.get(playerId);
        return player != null && player.isAdmin();
    }

    @Override
    public void broadcastLobbyState() {
        LobbyStateEvent event = new LobbyStateEvent(getAllPlayers());
        messageService.broadcastEvent(event);
    }

    @Override
    public void clear() {
        players.clear();
        log.info("Lobby cleared");
    }

    @Override
    public int getPlayerCount() {
        return players.size();
    }

    private PlayerColor assignColor() {
        List<PlayerColor> usedColors = players.values().stream().map(PlayerInfo::getColor).toList();

        for (PlayerColor color : availableColors) {
            if (!usedColors.contains(color)) {
                return color;
            }
        }
        return availableColors[0];
    }
}
