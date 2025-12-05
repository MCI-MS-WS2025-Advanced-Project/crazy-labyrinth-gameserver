package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.model.enums.PlayerControlStrategy;
import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerSessionState;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages session state for players in the game, including admin status and control strategy.
 */
@Service
public class PlayerSessionService {

    private final Map<String, PlayerSessionState> sessions = new ConcurrentHashMap<>();

    /**
     * Registers a new player in the session.
     *
     * @param playerId the unique identifier of the player
     * @param isAdmin whether the player is an admin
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
     *
     * @param playerId the unique identifier of the player to remove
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

    /**
     * Checks if a player has admin status.
     *
     * @param playerId the unique identifier of the player
     * @return true if the player is an admin, false otherwise
     */
    public boolean isAdmin(String playerId) {
        PlayerSessionState state = sessions.get(playerId);
        return state != null && state.isAdmin();
    }

    /**
     * Checks if any player in the session has admin status.
     *
     * @return true if at least one player is an admin, false otherwise
     */
    public boolean hasAnyAdmin() {
        return sessions.values().stream()
                .anyMatch(PlayerSessionState::isAdmin);
    }

    /**
     * Promotes the first registered player to admin and revokes admin status from others.
     */
    public void promoteFirstToAdmin() {
        sessions.values().forEach(state -> state.setAdmin(false));

        sessions.values().stream()
                .findFirst()
                .ifPresent(state -> state.setAdmin(true));
    }

    /**
     * Sets ready status for a player.
     *
     * @param playerId the unique identifier of the player
     * @param isReady true if the player is ready, false otherwise
     */
    public void setReady(String playerId, boolean isReady) {
        validatePlayerId(playerId);
        getOrCreateState(playerId).setReady(isReady);
    }

    /**
     * Checks if a player is ready.
     *
     * @param playerId the unique identifier of the player
     * @return true if the player is ready, false otherwise
     */
    public boolean isReady(String playerId) {
        PlayerSessionState state = sessions.get(playerId);
        return state != null && state.isReady();
    }

    /**
     * Checks if all registered players are ready.
     *
     * @return true if all players are ready, false otherwise
     */
    public boolean areAllPlayersReady() {
        if (sessions.isEmpty()) {
            return false;
        }
        return sessions.values().stream()
                .allMatch(PlayerSessionState::isReady);
    }

    /**
     * Sets the control strategy for a player.
     *
     * @param playerId the unique identifier of the player
     * @param strategy the control strategy (HUMAN or AI)
     */
    public void setControlStrategy(String playerId, PlayerControlStrategy strategy) {
        validatePlayerId(playerId);
        getOrCreateState(playerId).setControlStrategy(strategy);
    }

    /**
     * Checks if a player is AI-controlled.
     *
     * @param playerId the unique identifier of the player
     * @return true if the player is AI-controlled, false otherwise
     */
    public boolean isAiControlled(String playerId) {
        PlayerSessionState state = sessions.get(playerId);
        return state != null && state.getControlStrategy() == PlayerControlStrategy.AI;
    }

    /**
     * Sets the connection status for a player.
     *
     * @param playerId the unique identifier of the player
     * @param isConnected true if the player is connected, false otherwise
     */
    public void setConnected(String playerId, boolean isConnected) {
        validatePlayerId(playerId);
        getOrCreateState(playerId).setConnected(isConnected);
    }

    /**
     * Checks if a player is connected.
     *
     * @param playerId the unique identifier of the player
     * @return true if the player is connected, false otherwise
     */
    public boolean isConnected(String playerId) {
        PlayerSessionState state = sessions.get(playerId);
        return state != null && state.isConnected();
    }

    /**
     * Checks if all registered players are disconnected.
     *
     * @return true if all players are disconnected, false otherwise
     */
    public boolean areAllPlayersDisconnected() {
        if (sessions.isEmpty()) {
            return false;
        }
        return sessions.values().stream().noneMatch(PlayerSessionState::isConnected);
    }

    private PlayerSessionState getOrCreateState(String playerId) {
        return sessions.computeIfAbsent(playerId, PlayerSessionState::new);
    }

    private void validatePlayerId(String playerId) {
        if (playerId == null || playerId.isBlank()) {
            throw new IllegalArgumentException("Player ID cannot be null or blank");
        }
    }
}
