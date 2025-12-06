package mci.dibse.crazylabyrinth.gameserver.application.port;

import mci.dibse.crazylabyrinth.gameserver.application.model.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.AchievementType;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Treasure;

import java.util.List;

/**
 * Application port defining the contract for client notifications.
 * <p>
 * Abstracts the infrastructure concern of sending events to connected clients.
 * Allows for different notification implementations (WebSocket, polling, etc.)
 * while keeping the application layer decoupled from transport specifics.
 * </p>
 */
public interface NotificationServicePort {

    /**
     * Broadcasts the current lobby state to all connected clients.
     * @param players the list of players with their session state
     */
    void notifyLobbyState(List<PlayerWithSessionState> players);

    /**
     * Broadcasts game start notification to all clients with initial game state.
     * @param gameState the initial game state after starting
     */
    void notifyGameStarted(GameState gameState);

    /**
     * Broadcasts the current game state to all connected clients.
     * @param gameState the current game state
     */
    void notifyGameStateUpdate(GameState gameState);

    /**
     * Broadcasts turn information to all clients.
     * @param playerTurn the details of the current player's turn
     */
    void notifyPlayerTurn(PlayerTurn playerTurn);

    /**
     * Broadcasts achievement unlocked notification to all clients.
     * @param playerId the ID of the player who unlocked the achievement
     * @param achievementType the type of achievement unlocked
     */
    void notifyAchievementUnlocked(String playerId, AchievementType achievementType);

    /**
     * Broadcasts game over notification with final results and rankings to all clients.
     * @param winnerId the ID of the winning player (or null if no winner)
     * @param ranking the final ranking of all players
     */
    void notifyGameOver(String winnerId, List<RankingEntry> ranking);

    /**
     * Broadcasts player disconnection notification to all clients.
     * @param playerId the ID of the player who disconnected
     */
    void notifyPlayerDisconnected(String playerId);

    /**
     * Sends next treasure card notification to a specific player.
     * @param playerId the ID of the player
     * @param treasure the next treasure card assigned to the player
     */
    void sendNextTreasure(String playerId, Treasure treasure);

    /**
     * Sends connection acknowledgement to a specific player.
     * @param playerId the ID of the player to acknowledge
     * @param identifierToken the identifier token for the player's session
     */
    void sendConnectAck(String playerId, String identifierToken);

    /**
     * Sends server information to a specific player.
     * @param playerId the ID of the player
     */
    void sendServerInfo(String playerId);
}