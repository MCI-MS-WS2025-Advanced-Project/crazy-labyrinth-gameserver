package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerGameStats;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Service for tracking player statistics during gameplay.
 * <p>
 * Maintains per-player statistics including steps taken, tiles pushed, and treasures collected.
 * This is an application-layer concern as statistics tracking is not part of the core game logic.
 * </p>
 */
@Service
public class PlayerStatisticsService {

    /**
     * Map of player ID to their current game statistics.
     */
    private final Map<String, PlayerGameStats> playerStats = new HashMap<>();

    /**
     * Resets all player statistics (typically called when a new game starts).
     */
    public void resetAllStatistics() {
        playerStats.clear();
    }

    /**
     * Gets or creates statistics for a player.
     * @param playerId the player ID
     * @return the player's statistics
     */
    private PlayerGameStats getOrCreateStats(String playerId) {
        return playerStats.computeIfAbsent(playerId, id -> {
            PlayerGameStats stats = new PlayerGameStats();
            stats.setStepsTaken(0);
            stats.setTilesPushed(0);
            stats.setTreasuresCollected(0);
            return stats;
        });
    }

    /**
     * Increments the step counter for a player.
     * @param playerId the player ID
     */
    public void incrementSteps(String playerId) {
        PlayerGameStats stats = getOrCreateStats(playerId);
        stats.setStepsTaken(stats.getStepsTaken() + 1);
    }

    /**
     * Increments the tiles pushed counter for a player.
     * @param playerId the player ID
     */
    public void incrementTilesPushed(String playerId) {
        PlayerGameStats stats = getOrCreateStats(playerId);
        stats.setTilesPushed(stats.getTilesPushed() + 1);
    }

    /**
     * Increments the treasures collected counter for a player.
     * @param playerId the player ID
     */
    public void incrementTreasuresCollected(String playerId) {
        PlayerGameStats stats = getOrCreateStats(playerId);
        stats.setTreasuresCollected(stats.getTreasuresCollected() + 1);
    }

    /**
     * Gets the current statistics for a player.
     * @param playerId the player ID
     * @return the player's statistics, or a new empty stats object if not found
     */
    public PlayerGameStats getStatistics(String playerId) {
        return getOrCreateStats(playerId);
    }

    /**
     * Gets all player statistics.
     * @return a map of player IDs to their statistics
     */
    public Map<String, PlayerGameStats> getAllStatistics() {
        return new HashMap<>(playerStats);
    }
}

