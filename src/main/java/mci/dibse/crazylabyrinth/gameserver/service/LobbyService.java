package mci.dibse.crazylabyrinth.gameserver.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import mci.dibse.crazylabyrinth.gameserver.message.event.ConnectAckEvent;
import mci.dibse.crazylabyrinth.gameserver.message.event.LobbyStateEvent;
import mci.dibse.crazylabyrinth.gameserver.message.event.PlayerDisconnectedEvent;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerInfo;
import mci.dibse.crazylabyrinth.gameserver.model.enums.PlayerColor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Service managing the game lobby and player connections.
 */
@Service
public class LobbyService {

    private static final Logger log = LoggerFactory.getLogger(LobbyService.class);

    private static final int MAX_USERNAME_LENGTH = 100;
    private static final String USERNAME_PATTERN = "^[a-zA-Z0-9_-]+$";

    private final SessionManager sessionManager;
    private final MessageService messageService;
    private final GameService gameService;
    private final int maxPlayers;

    public LobbyService(SessionManager sessionManager,
                       MessageService messageService,
                       GameService gameService,
                       @Value("${game.lobby.max-players:4}") int maxPlayers) {
        this.sessionManager = sessionManager;
        this.messageService = messageService;
        this.gameService = gameService;
        this.maxPlayers = maxPlayers;
    }

    private final Map<String, PlayerInfo> players = new ConcurrentHashMap<>();
    private final PlayerColor[] availableColors =
            {PlayerColor.RED, PlayerColor.BLUE, PlayerColor.GREEN, PlayerColor.YELLOW};

    /**
     * Add a player to the lobby.
     *
     * @param sessionId the session ID
     * @param username the username
     * @param existingPlayerId optional existing player ID for reconnection
     * @return the player ID, or null if adding failed
     */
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
        boolean usernameExists = players.values().stream()
            .anyMatch(p -> p.getName().equals(username) &&
                         (!p.getId().equals(existingPlayerId)));
        if (usernameExists) {
            log.warn("Cannot add player - username already exists: {}", username);
            return null;
        }

        // Check if this session already has a player
        String existingPlayerForSession = sessionManager.getPlayerIdBySessionId(sessionId);
        if (existingPlayerForSession != null) {
            log.warn("Cannot add player - session {} already has player {}",
                sessionId, existingPlayerForSession);
            return null;
        }

        String playerId;

        // Check if reconnecting with existing player ID
        if (existingPlayerId != null && !existingPlayerId.trim().isEmpty()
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
        messageService.sendToSession(sessionId, new ConnectAckEvent(playerId));

        broadcastLobbyState();

        return playerId;
    }

    /**
     * Remove a player from the lobby.
     *
     * @param playerId the player ID
     */
    public void removePlayer(String playerId) {
        PlayerInfo removed = players.remove(playerId);
        if (removed != null) {
            log.info("Player {} removed from lobby", removed.getName());

            messageService.broadcast(new PlayerDisconnectedEvent(playerId));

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

    /**
     * Get a player by ID.
     *
     * @param playerId the player ID
     * @return the player info, or null if not found
     */
    public PlayerInfo getPlayer(String playerId) {
        if (playerId == null) {
            return null;
        }
        return players.get(playerId);
    }

    /**
     * Get all players in the lobby.
     *
     * @return list of all players
     */
    public List<PlayerInfo> getAllPlayers() {
        return new ArrayList<>(players.values());
    }

    /**
    /**
     *
     * @param playerId the player ID
     * @return true if admin, false otherwise
     */
    public boolean isAdmin(String playerId) {
        if (playerId == null) {
            return false;
        }
        PlayerInfo player = players.get(playerId);
        return player != null && player.isAdmin();
    }

    /**
     * Broadcast the current lobby state to all connected clients.
     */
    public void broadcastLobbyState() {
        LobbyStateEvent event = new LobbyStateEvent(getAllPlayers());
        messageService.broadcast(event);
    }

    /**
     * Assign an available color to a new player.
     *
     * @return an available player color
     */
    private PlayerColor assignColor() {
        List<PlayerColor> usedColors =
                players.values().stream().map(PlayerInfo::getColor).toList();

        for (PlayerColor color : availableColors) {
            if (!usedColors.contains(color)) {
                return color;
            }
        }
        return availableColors[0];
    }

    /**
     * Clear all players from the lobby.
     */
    public void clear() {
        players.clear();
        log.info("Lobby cleared");
    }

    /**
     * Get the number of players in the lobby.
     *
     * @return the number of players
     */
    public int getPlayerCount() {
        return players.size();
    }
}