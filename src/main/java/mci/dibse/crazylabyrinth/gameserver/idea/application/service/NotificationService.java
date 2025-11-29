package mci.dibse.crazylabyrinth.gameserver.idea.application.service;

import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.RankingEntry;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.AchievementType;

import java.util.List;

public interface NotificationService {

    /**
     * Broadcasts the current list of players in the lobby.
     */
    void notifyLobbyState(Game game);

    /**
     * Broadcasts that the game has officially started (initial board state).
     */
    void notifyGameStarted(Game game);

    /**
     * Broadcasts the full current state (Board + Players).
     * Call this after every move or push.
     */
    void notifyGameStateUpdate(Game game);

    /**
     * Broadcasts whose turn it is and what the spare tile looks like.
     */
    void notifyPlayerTurn(Player currentPlayer, Integer turnTimeLimitSeconds);

    /**
     * Unicast: Tells a specific player what their next target card is.
     */
    void notifyNextTreasure(String playerId, Treasure treasure);

    /**
     * Broadcasts that a player has unlocked an achievement.
     */
    void notifyAchievementUnlocked(String playerId, AchievementType achievementType);

    /**
     * Broadcasts the final results.
     */
    void notifyGameOver(Player winner, List<RankingEntry> ranking);

    /**
     * Broadcasts that a player has disconnected.
     */
    void notifyPlayerDisconnected(String playerId);


    /**
     * Unicast: Acknowledges a successful connection with assigned Player ID.
     */
    void sendConnectAck(String playerId);
}