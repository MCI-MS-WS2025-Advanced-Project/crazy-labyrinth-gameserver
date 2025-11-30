package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.shared.model.RankingEntry;
import mci.dibse.crazylabyrinth.gameserver.shared.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.AchievementType;

import java.util.List;

/**
 * NotificationService provides methods for broadcasting game events and updates to clients.
 * <p>
 * Implementations should deliver notifications for lobby state, game start, game state updates,
 * player turns, achievements, game over, player disconnections, and connection acknowledgements.
 * </p>
 */
public interface NotificationService {

    /**
     * Broadcasts the current list of players in the lobby to all clients.
     * @param game the current game lobby state
     */
    void notifyLobbyState(Game game);

    /**
     * Broadcasts that the game has officially started, including the initial board state.
     * @param game the game instance that has started
     */
    void notifyGameStarted(Game game);

    /**
     * Broadcasts the full current state of the game (board and players) to all clients.
     * Should be called after every move or push.
     * @param game the current game state
     */
    void notifyGameStateUpdate(Game game);

    /**
     * Broadcasts whose turn it is and the current spare tile to all clients.
     * @param currentPlayer the player whose turn it is
     * @param extraTile the extra tile that the player can push
     * @param turnTimeLimitSeconds the time limit for the turn in seconds
     */
    void notifyPlayerTurn(Player currentPlayer, Tile extraTile, Integer turnTimeLimitSeconds);


    /**
     * Broadcasts that a player has unlocked an achievement to all clients.
     * @param playerId the ID of the player who unlocked the achievement
     * @param achievementType the type of achievement unlocked
     */
    void notifyAchievementUnlocked(String playerId, AchievementType achievementType);

    /**
     * Broadcasts the final results of the game, including the winner and ranking.
     * @param winner the winning player
     * @param ranking the final ranking of all players
     */
    void notifyGameOver(Player winner, List<RankingEntry> ranking);

    /**
     * Broadcasts that a player has disconnected from the game to all clients.
     * @param playerId the ID of the disconnected player
     */
    void notifyPlayerDisconnected(String playerId);

    /**
     * Sends a unicast notification to a specific player about their next target treasure card.
     * @param playerId the ID of the player to notify
     * @param treasure the next treasure card for the player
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