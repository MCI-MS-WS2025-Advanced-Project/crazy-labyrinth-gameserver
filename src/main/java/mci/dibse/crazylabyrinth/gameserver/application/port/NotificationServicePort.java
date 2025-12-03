package mci.dibse.crazylabyrinth.gameserver.application.port;

import mci.dibse.crazylabyrinth.gameserver.application.model.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.AchievementType;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Treasure;

import java.util.List;

/**
 * NotificationService provides methods for broadcasting game events and updates to clients.
 * <p>
 * Phase 5 Refactoring: Uses EnrichedPlayer to combine domain state with session state.
 * Application layer enriches players before passing to infrastructure, keeping infrastructure
 * free from application service dependencies (proper hexagonal architecture).
 * </p>
 * <p>
 * Addresses Issue #27: No Clear Application Boundary
 * Addresses Issue #13: Notification Service Interface Uses Domain Models
 * </p>
 */
public interface NotificationServicePort {

    /**
     * Broadcasts the current list of players in the lobby to all clients.
     * Players are enriched with session state by application layer.
     * @param players the list of enriched players
     */
    void notifyLobbyState(List<PlayerWithSessionState> players);

    /**
     * Broadcasts that the game has officially started, including the initial board state.
     * @param gameState the initial game state
     */
    void notifyGameStarted(GameState gameState);

    /**
     * Broadcasts the full current state of the game (board and players) to all clients.
     * Should be called after every move or push.
     * @param gameState the current game state as DTO
     */
    void notifyGameStateUpdate(GameState gameState);

    /**
     * Broadcasts whose turn it is and the current spare tile to all clients.
     * @param playerTurn the player turn information as DTO
     */
    void notifyPlayerTurn(PlayerTurn playerTurn);

    /**
     * Broadcasts that a player has unlocked an achievement to all clients.
     * @param playerId the ID of the player who unlocked the achievement
     * @param achievementType the type of achievement unlocked
     */
    void notifyAchievementUnlocked(String playerId, AchievementType achievementType);

    /**
     * Broadcasts the final results of the game, including the winner and ranking.
     * @param winnerId the ID of the winning player (may be null if no winner)
     * @param ranking the final ranking of all players
     */
    void notifyGameOver(String winnerId, List<RankingEntry> ranking);

    /**
     * Broadcasts that a player has disconnected from the game to all clients.
     * @param playerId the ID of the disconnected player
     */
    void notifyPlayerDisconnected(String playerId);

    /**
     * Sends a unicast notification to a specific player about their next target treasure card.
     * @param playerId the ID of the player to notify
     * @param treasure the next treasure card for the player as DTO
     */
    void sendNextTreasure(String playerId, Treasure treasure);

    /**
     * Sends a unicast acknowledgement to a player for a successful connection, including their assigned Player ID.
     * @param playerId the ID of the player to acknowledge
     */
    void sendConnectAck(String playerId);

    /**
     * Sends a unicast notification to a player with their current game information.
     * @param playerId the ID of the player to notify
     */
    void sendServerInfo(String playerId);
}