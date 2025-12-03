package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerControlStrategy;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Application service that manages game session state for players.
 * <p>
 * This is an application-layer concern - the domain doesn't care about session management.
 * The domain only cares about game rules; this service manages who is admin, who is ready,
 * and other session-related coordination.
 * </p>
 * <p>
 * Follows pure DDD principles: Domain = Game Rules, Application = Session Orchestration
 * </p>
 * <p>
 * Thread-safe using ConcurrentHashMap for multi-threaded access.
 * </p>
 */
@Service
public class PlayerSessionService {

    /**
     * Maps playerId -> session state.
     * Thread-safe for concurrent access from WebSocket handlers.
     */
    private final Map<String, PlayerSessionState> sessions = new ConcurrentHashMap<>();

    /**
     * Sets a player as admin.
     * @param playerId the player ID
     */
    public void setAdmin(String playerId, boolean isAdmin) {
        if (playerId == null) {
            throw new IllegalArgumentException("Player ID cannot be null");
        }
        sessions.computeIfAbsent(playerId, PlayerSessionState::new)
                .setAdmin(isAdmin);
    }

    /**
     * Checks if a player is admin.
     * @param playerId the player ID
     * @return true if the player is admin, false otherwise
     */
    public boolean isAdmin(String playerId) {
        return sessions.getOrDefault(playerId, new PlayerSessionState(playerId))
                .isAdmin();
    }

    /**
     * Sets a player's ready status.
     * @param playerId the player ID
     * @param isReady the ready status
     */
    public void setReady(String playerId, boolean isReady) {
        if (playerId == null) {
            throw new IllegalArgumentException("Player ID cannot be null");
        }
        sessions.computeIfAbsent(playerId, PlayerSessionState::new)
                .setReady(isReady);
    }

    /**
     * Checks if a player is ready.
     * @param playerId the player ID
     * @return true if the player is ready, false otherwise
     */
    public boolean isReady(String playerId) {
        return sessions.getOrDefault(playerId, new PlayerSessionState(playerId))
                .isReady();
    }

    /**
     * Checks if all given players are ready.
     * @param playerIds list of player IDs to check
     * @return true if all players are ready
     */
    public boolean areAllPlayersReady(List<String> playerIds) {
        if (playerIds == null || playerIds.isEmpty()) {
            return false;
        }
        return playerIds.stream().allMatch(this::isReady);
    }

    /**
     * Checks if any player in the list is admin.
     * @param playerIds list of player IDs
     * @return true if at least one player is admin
     */
    public boolean hasAdmin(List<String> playerIds) {
        return playerIds.stream().anyMatch(this::isAdmin);
    }

    /**
     * Promotes the first player in the list to admin.
     * Removes admin from all others.
     * @param playerIds list of player IDs
     */
    public void promoteFirstToAdmin(List<String> playerIds) {
        if (playerIds == null || playerIds.isEmpty()) {
            return;
        }
        // Remove admin from all
        playerIds.forEach(id -> setAdmin(id, false));
        // Set first as admin
        setAdmin(playerIds.getFirst(), true);
    }

    /**
     * Initializes a new player session with default values.
     * @param playerId the player ID
     * @param isAdmin whether the player is admin
     */
    public void initializePlayer(String playerId, boolean isAdmin) {
        if (playerId == null) {
            throw new IllegalArgumentException("Player ID cannot be null");
        }
        PlayerSessionState state = new PlayerSessionState(playerId);
        state.setAdmin(isAdmin);
        state.setReady(false);
        sessions.put(playerId, state);
    }

    /**
     * Removes a player from session tracking.
     * @param playerId the player ID to remove
     */
    public void removePlayer(String playerId) {
        sessions.remove(playerId);
    }

    /**
     * Resets all session state.
     * Clears all player sessions.
     */
    public void resetSession() {
        sessions.clear();
    }

    /**
     * Checks if a player is AI-controlled.
     * @param playerId the player ID
     * @return true if AI-controlled, false otherwise
     */
    public boolean isAiControlled(String playerId) {
        PlayerSessionState state = sessions.get(playerId);
        return state != null && state.controlStrategy == PlayerControlStrategy.AI;
    }

    /**
     * Checks if all given players are AI-controlled.
     * @param playerIds list of player IDs to check
     * @return true if all players are AI-controlled
     */    public boolean areAllAiControlled(List<String> playerIds) {
        if (playerIds == null || playerIds.isEmpty()) {
            return false;
        }
        return playerIds.stream().allMatch(this::isAiControlled);
    }

    /**
     * Sets the control strategy for a player.
     * @param playerId the player ID
     * @param strategy the control strategy to set
     */
    public void setControlStrategy(String playerId, PlayerControlStrategy strategy) {
        sessions.computeIfAbsent(playerId, PlayerSessionState::new)
                .controlStrategy = strategy;
    }

    /**
     * Represents the session state for a single player.
     * Contains session-level concerns that are NOT part of the domain model.
     */
    private static class PlayerSessionState {
        private final String playerId;
        private boolean isAdmin;
        private boolean isReady;
        private PlayerControlStrategy controlStrategy;

        public PlayerSessionState(String playerId) {
            this.playerId = playerId;
            this.isAdmin = false;
            this.isReady = false;
            this.controlStrategy = PlayerControlStrategy.HUMAN;
        }

        public boolean isAdmin() {
            return isAdmin;
        }

        public void setAdmin(boolean admin) {
            isAdmin = admin;
        }

        public boolean isReady() {
            return isReady;
        }

        public void setReady(boolean ready) {
            isReady = ready;
        }

        public String getPlayerId() {
            return playerId;
        }
    }
}

