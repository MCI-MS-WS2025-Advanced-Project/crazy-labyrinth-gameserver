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
import mci.dibse.crazylabyrinth.gameserver.session.SessionManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Service managing the game lobby and player connections.
 */
@Service
public class LobbyService {

    private static final Logger log = LoggerFactory.getLogger(LobbyService.class);

    private final SessionManager sessionManager;
    private final MessageService messageService;

    public LobbyService(SessionManager sessionManager, MessageService messageService) {
        this.sessionManager = sessionManager;
        this.messageService = messageService;
    }

    @Value("${game.lobby.max-players:4}")
    private int maxPlayers;

    private final Map<String, PlayerInfo> players = new ConcurrentHashMap<>();
    private final PlayerColor[] availableColors =
            {PlayerColor.RED, PlayerColor.BLUE, PlayerColor.GREEN, PlayerColor.YELLOW};

    /**
     * Add a player to the lobby.
     *
     * @param sessionId the session ID
     * @param username the username
     * @param existingPlayerId optional existing player ID for reconnection
     * @return the player ID
     */
    public String addPlayer(String sessionId, String username, String existingPlayerId) {
        String playerId;

        // Check if reconnecting with existing player ID
        if (existingPlayerId != null && players.containsKey(existingPlayerId)) {
            playerId = existingPlayerId;
            PlayerInfo player = players.get(playerId);
            player.setReady(true);
            log.info("Player {} reconnected as {}", username, playerId);
        } else {
            // Create new player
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

        // Associate player with session
        sessionManager.associatePlayerWithSession(playerId, sessionId);

        // Send acknowledgment to the connecting player
        messageService.sendToSession(sessionId, new ConnectAckEvent(playerId));

        // Broadcast lobby state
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

            // Broadcast player disconnected event
            messageService.broadcast(new PlayerDisconnectedEvent(playerId));

            // If removed player was admin, assign new admin
            if (removed.isAdmin() && !players.isEmpty()) {
                PlayerInfo newAdmin = players.values().iterator().next();
                newAdmin.setAdmin(true);
            }

            // Broadcast updated lobby state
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
     * Check if a player is admin.
     *
     * @param playerId the player ID
     * @return true if admin, false otherwise
     */
    public boolean isAdmin(String playerId) {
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
        return availableColors[0]; // Fallback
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