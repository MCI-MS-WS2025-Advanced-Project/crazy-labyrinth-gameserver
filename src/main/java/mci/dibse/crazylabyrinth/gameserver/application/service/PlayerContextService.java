package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerGameStats;
import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerSessionState;
import mci.dibse.crazylabyrinth.gameserver.application.model.enums.PlayerControlStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service for managing player-related context, including session management, identifier tokens, and game statistics.
 */
@Service
public class PlayerContextService {

    private static final Logger log = LoggerFactory.getLogger(PlayerContextService.class);

    private final Map<String, PlayerSessionState> sessions = new ConcurrentHashMap<>();
    private final Map<String, String> tokenToPlayerIdMap = new ConcurrentHashMap<>();
    private final Map<String, String> playerIdToTokenMap = new ConcurrentHashMap<>();
    private final Map<String, PlayerGameStats> playerStats = new HashMap<>();

    /**
     * Resets game-specific data while preserving session state and tokens.
     */
    public void prepareForNewGame() {
        log.info("Preparing player context for new game - resetting statistics");
        playerStats.clear();
    }

    /**
     * Resets game-specific data and unregisters disconnected players.
     * Disconnected players are removed from the session entirely.
     *
     * @param disconnectedPlayerIds IDs of disconnected players.
     */
    public void prepareForLobbyReturn(List<String> disconnectedPlayerIds) {
        log.info("Preparing player context for lobby return");
        playerStats.clear();
        for (String playerId : disconnectedPlayerIds) {
            invalidateTokenForPlayer(playerId);
            unregisterPlayer(playerId);
        }
        log.debug("Unregistered {} disconnected players from session", disconnectedPlayerIds.size());
    }

    /**
     * Clears all sessions, tokens, and statistics.
     */
    public void resetAll() {
        log.info("Performing complete reset of player context");
        sessions.clear();
        tokenToPlayerIdMap.clear();
        playerIdToTokenMap.clear();
        playerStats.clear();
        log.debug("All player context cleared");
    }

    /**
     * Resets game-specific data without changing session or token state.
     */
    public void resetGameData() {
        log.debug("Resetting game-specific player data");
        playerStats.clear();
    }

    /**
     * Registers a new player in the session.
     *
     * @param playerId Unique identifier of the player.
     * @param isAdmin  Whether the player is an admin.
     */
    public void registerPlayer(String playerId, boolean isAdmin) {
        validatePlayerId(playerId);
        PlayerSessionState state = new PlayerSessionState(playerId);
        state.setAdmin(isAdmin);
        state.setControlStrategy(PlayerControlStrategy.HUMAN);
        sessions.put(playerId, state);
        log.debug("Registered player {} (admin: {})", playerId, isAdmin);
    }

    /**
     * Unregisters a player from the session.
     *
     * @param playerId Unique identifier of the player to remove.
     */
    public void unregisterPlayer(String playerId) {
        sessions.remove(playerId);
        log.debug("Unregistered player {}", playerId);
    }

    /**
     * Checks if a player has admin status.
     *
     * @param playerId Unique identifier of the player.
     * @return True if the player is an admin, false otherwise.
     */
    public boolean isAdmin(String playerId) {
        PlayerSessionState state = sessions.get(playerId);
        return state != null && state.isAdmin();
    }

    /**
     * Checks if any player in the session has admin status.
     *
     * @return True if at least one player is an admin, false otherwise.
     */
    public boolean hasAnyAdmin() {
        return sessions.values().stream().anyMatch(PlayerSessionState::isAdmin);
    }

    /**
     * Promotes the first registered player to admin and revokes admin status from others.
     */
    public void promoteFirstToAdmin() {
        sessions.values().forEach(state -> state.setAdmin(false));
        sessions.values().stream().findFirst().ifPresent(state -> {
            state.setAdmin(true);
            log.info("Promoted player {} to admin", state.getPlayerId());
        });
    }

    /**
     * Sets the control strategy for a player.
     *
     * @param playerId Unique identifier of the player.
     * @param strategy Control strategy (HUMAN or AI).
     */
    public void setControlStrategy(String playerId, PlayerControlStrategy strategy) {
        validatePlayerId(playerId);
        getOrCreateState(playerId).setControlStrategy(strategy);
        log.debug("Set control strategy for player {} to {}", playerId, strategy);
    }

    /**
     * Checks if a player is AI-controlled.
     *
     * @param playerId Unique identifier of the player.
     * @return True if the player is AI-controlled, false otherwise.
     */
    public boolean isAiControlled(String playerId) {
        PlayerSessionState state = sessions.get(playerId);
        return state != null && state.getControlStrategy() == PlayerControlStrategy.AI;
    }

    /**
     * Sets the connection status for a player.
     *
     * @param playerId    Unique identifier of the player.
     * @param isConnected True if the player is connected, false otherwise.
     */
    public void setConnected(String playerId, boolean isConnected) {
        validatePlayerId(playerId);
        getOrCreateState(playerId).setConnected(isConnected);
        log.debug("Set connection status for player {} to {}", playerId, isConnected);
    }

    /**
     * Checks if a player is connected.
     *
     * @param playerId Unique identifier of the player.
     * @return True if the player is connected, false otherwise.
     */
    public boolean isConnected(String playerId) {
        PlayerSessionState state = sessions.get(playerId);
        return state != null && state.isConnected();
    }

    /**
     * Checks if all registered players are disconnected.
     *
     * @return True if all players are disconnected, false otherwise.
     */
    public boolean areAllPlayersDisconnected() {
        if (sessions.isEmpty()) {
            return true;
        }
        return sessions.values().stream().noneMatch(PlayerSessionState::isConnected);
    }

    /**
     * Generates a new identifier token for a player.
     *
     * @param playerId Player ID.
     * @return Generated identifier token.
     */
    public String generateToken(String playerId) {
        validatePlayerId(playerId);
        String existingToken = playerIdToTokenMap.get(playerId);
        if (existingToken != null) {
            log.debug("Returning existing token for player {}", playerId);
            return existingToken;
        }
        String token = UUID.randomUUID().toString();
        tokenToPlayerIdMap.put(token, playerId);
        playerIdToTokenMap.put(playerId, token);
        log.debug("Generated new token for player {}", playerId);
        return token;
    }

    /**
     * Validates a token and returns the associated player ID if valid.
     *
     * @param token Identifier token to validate.
     * @return Player ID if the token is valid, null otherwise.
     */
    public String getPlayerIdByToken(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        return tokenToPlayerIdMap.get(token);
    }

    /**
     * Invalidates the token for a specific player.
     *
     * @param playerId Player ID whose token should be invalidated.
     */
    public void invalidateTokenForPlayer(String playerId) {
        String token = playerIdToTokenMap.remove(playerId);
        if (token != null) {
            tokenToPlayerIdMap.remove(token);
            log.debug("Invalidated token for player {}", playerId);
        }
    }

    /**
     * Checks if a token is valid.
     *
     * @param token Token to check.
     * @return True if the token is valid, false otherwise.
     */
    public boolean isValidToken(String token) {
        return token != null && !token.isBlank() && tokenToPlayerIdMap.containsKey(token);
    }

    /**
     * Clears all tokens.
     */
    public void clearAllTokens() {
        tokenToPlayerIdMap.clear();
        playerIdToTokenMap.clear();
        log.debug("Cleared all identifier tokens");
    }

    /**
     * Increments the step counter for a player.
     *
     * @param playerId Player ID.
     */
    public void incrementSteps(String playerId) {
        PlayerGameStats stats = getOrCreateStats(playerId);
        stats.setStepsTaken(stats.getStepsTaken() + 1);
    }

    /**
     * Increments the tiles pushed counter for a player.
     *
     * @param playerId Player ID.
     */
    public void incrementTilesPushed(String playerId) {
        PlayerGameStats stats = getOrCreateStats(playerId);
        stats.setTilesPushed(stats.getTilesPushed() + 1);
    }

    /**
     * Increments the treasures collected counter for a player.
     *
     * @param playerId Player ID.
     */
    public void incrementTreasuresCollected(String playerId) {
        PlayerGameStats stats = getOrCreateStats(playerId);
        stats.setTreasuresCollected(stats.getTreasuresCollected() + 1);
    }

    /**
     * Gets the current statistics for a player.
     *
     * @param playerId Player ID.
     * @return Player's statistics.
     */
    public PlayerGameStats getStatistics(String playerId) {
        return getOrCreateStats(playerId);
    }

    /**
     * Gets all player statistics.
     *
     * @return Immutable copy of all player statistics.
     */
    public Map<String, PlayerGameStats> getAllStatistics() {
        return new HashMap<>(playerStats);
    }

    private PlayerSessionState getOrCreateState(String playerId) {
        return sessions.computeIfAbsent(playerId, PlayerSessionState::new);
    }

    private PlayerGameStats getOrCreateStats(String playerId) {
        return playerStats.computeIfAbsent(playerId, id -> {
            PlayerGameStats stats = new PlayerGameStats();
            stats.setStepsTaken(0);
            stats.setTilesPushed(0);
            stats.setTreasuresCollected(0);
            return stats;
        });
    }

    private void validatePlayerId(String playerId) {
        if (playerId == null || playerId.isBlank()) {
            throw new IllegalArgumentException("Player ID cannot be null or blank");
        }
    }
}
