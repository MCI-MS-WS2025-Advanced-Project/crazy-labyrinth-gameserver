package mci.dibse.crazylabyrinth.gameserver.application.port;

import mci.dibse.crazylabyrinth.gameserver.application.dto.enums.AchievementType;
import mci.dibse.crazylabyrinth.gameserver.application.dto.notification.GameOver;
import mci.dibse.crazylabyrinth.gameserver.application.dto.game.GameState;
import mci.dibse.crazylabyrinth.gameserver.application.dto.notification.PlayerTurn;
import mci.dibse.crazylabyrinth.gameserver.application.dto.game.Treasure;
import mci.dibse.crazylabyrinth.gameserver.application.dto.PlayerInfo;

import java.util.List;

/**
 * NotificationService provides methods for broadcasting game events and updates to clients.
 * <p>
 * Uses DTOs at the interface boundary to prevent infrastructure layer from depending
 * on domain models, following Clean Architecture principles.
 * </p>
 * <p>
 * Addresses Issue #27: No Clear Application Boundary
 * Addresses Issue #13: Notification Service Interface Uses Domain Models
 * </p>
 */
public interface NotificationServicePort {

    /**
     * Broadcasts the current list of players in the lobby to all clients.
     * @param players the list of player information in the lobby
     */
    void notifyLobbyState(List<PlayerInfo> players);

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
     * @param gameOver the game over information as DTO
     */
    void notifyGameOver(GameOver gameOver);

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