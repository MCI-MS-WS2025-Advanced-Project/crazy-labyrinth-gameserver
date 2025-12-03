package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.model.enums.PlayerControlStrategy;
import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerSessionState;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages session state for all players in the current game session.
 * <p>
 * This is a stateful application service that maintains session-specific data
 * that is NOT part of the domain model (admin status, ready status, AI control).
 * The domain only cares about game rules; this service manages session coordination.
 * </p>
 * <p>
 * Thread-safe using ConcurrentHashMap for concurrent WebSocket handler access.
 * </p>
 */
@Service
public class PlayerSessionService {

    private final Map<String, PlayerSessionState> sessions = new ConcurrentHashMap<>();

    // ========== Player Registration ==========

    /**
     * Registers a new player in the session.
     * @param playerId the player ID
     * @param isAdmin whether the player is admin
     */
    public void registerPlayer(String playerId, boolean isAdmin) {
        validatePlayerId(playerId);

        PlayerSessionState state = new PlayerSessionState(playerId);
        state.setAdmin(isAdmin);
        state.setReady(false);
        state.setControlStrategy(PlayerControlStrategy.HUMAN);

        sessions.put(playerId, state);
    }

    /**
     * Unregisters a player from the session.
     * @param playerId the player ID to remove
     */
    public void unregisterPlayer(String playerId) {
        sessions.remove(playerId);
    }

    /**
     * Clears all session state.
     */
    public void clearAll() {
        sessions.clear();
    }

    // ========== Admin Management ==========

    /**
     * Sets admin status for a player.
     * @param playerId the player ID
     * @param isAdmin true to grant admin, false to revoke
     */
    public void setAdmin(String playerId, boolean isAdmin) {
        validatePlayerId(playerId);
        getOrCreateState(playerId).setAdmin(isAdmin);
    }

    /**
     * Checks if a player is admin.
     * @param playerId the player ID
     * @return true if the player is admin
     */
    public boolean isAdmin(String playerId) {
        PlayerSessionState state = sessions.get(playerId);
        return state != null && state.isAdmin();
    }

    /**
     * Checks if any registered player is admin.
     * @return true if at least one player is admin
     */
    public boolean hasAnyAdmin() {
        return sessions.values().stream()
                .anyMatch(PlayerSessionState::isAdmin);
    }

    /**
     * Promotes the first registered player to admin.
     * Removes admin from all others.
     */
    public void promoteFirstToAdmin() {
        sessions.values().forEach(state -> state.setAdmin(false));

        sessions.values().stream()
                .findFirst()
                .ifPresent(state -> state.setAdmin(true));
    }

    // ========== Ready Status Management ==========

    /**
     * Sets ready status for a player.
     * @param playerId the player ID
     * @param isReady true if ready, false otherwise
     */
    public void setReady(String playerId, boolean isReady) {
        validatePlayerId(playerId);
        getOrCreateState(playerId).setReady(isReady);
    }

    /**
     * Checks if a player is ready.
     * @param playerId the player ID
     * @return true if the player is ready
     */
    public boolean isReady(String playerId) {
        PlayerSessionState state = sessions.get(playerId);
        return state != null && state.isReady();
    }

    /**
     * Checks if all registered players are ready.
     * @return true if all players are ready
     */
    public boolean areAllPlayersReady() {
        if (sessions.isEmpty()) {
            return false;
        }
        return sessions.values().stream()
                .allMatch(PlayerSessionState::isReady);
    }

    // ========== Control Strategy Management ==========

    /**
     * Sets the control strategy for a player.
     * @param playerId the player ID
     * @param strategy the control strategy (HUMAN or AI)
     */
    public void setControlStrategy(String playerId, PlayerControlStrategy strategy) {
        validatePlayerId(playerId);
        getOrCreateState(playerId).setControlStrategy(strategy);
    }

    /**
     * Checks if a player is AI-controlled.
     * @param playerId the player ID
     * @return true if AI-controlled
     */
    public boolean isAiControlled(String playerId) {
        PlayerSessionState state = sessions.get(playerId);
        return state != null && state.getControlStrategy() == PlayerControlStrategy.AI;
    }

    /**
     * Checks if all registered players are AI-controlled.
     * @return true if all players are AI-controlled
     */
    public boolean areAllPlayersAiControlled() {
        if (sessions.isEmpty()) {
            return false;
        }
        return sessions.values().stream()
                .allMatch(state -> state.getControlStrategy() == PlayerControlStrategy.AI);
    }

    // ========== Helper Methods ==========

    private PlayerSessionState getOrCreateState(String playerId) {
        return sessions.computeIfAbsent(playerId, PlayerSessionState::new);
    }

    private void validatePlayerId(String playerId) {
        if (playerId == null || playerId.isBlank()) {
            throw new IllegalArgumentException("Player ID cannot be null or blank");
        }
    }
}

