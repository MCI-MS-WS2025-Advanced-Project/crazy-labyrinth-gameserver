package mci.dibse.crazylabyrinth.gameserver.application.model;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Application model representing a player's ranking position after game completion.
 * <p>
 * Contains the player ID, final rank, score, and detailed game statistics.
 * Used by the application to communicate final game results to the presentation layer.
 * </p>
 */
@Data
@AllArgsConstructor
public class RankingEntry {
    /**
     * The unique identifier of the ranked player.
     */
    private String playerId;

    /**
     * The final ranking position (1st, 2nd, 3rd, etc.).
     */
    private int rank;

    /**
     * The total score earned by the player in this game.
     */
    private int score;

    /**
     * Detailed game statistics for this player.
     */
    private PlayerGameStats stats;
}
