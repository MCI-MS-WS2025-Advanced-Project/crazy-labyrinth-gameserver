package mci.dibse.crazylabyrinth.gameserver.application.event;

import mci.dibse.crazylabyrinth.gameserver.application.model.RankingEntry;
import java.util.List;

/**
 * Application event published when a game ends and game over notification must be sent.
 * <p>
 * Contains the winner (if any) and the final ranking of all players.
 * Ranking information is calculated at the application layer based on treasure collection.
 * </p>
 */
public class GameOverNotificationEvent extends ApplicationEvent {

    /**
     * The ID of the winning player, or null if no winner.
     */
    private final String winnerId;

    /**
     * The final ranking of all players.
     */
    private final List<RankingEntry> ranking;

    /**
     * Constructs a GameOverNotificationEvent with game completion data.
     * @param winnerId the ID of the winning player (or null)
     * @param ranking the final ranking of all players
     */
    public GameOverNotificationEvent(String winnerId, List<RankingEntry> ranking) {
        super();
        this.winnerId = winnerId;
        this.ranking = ranking;
    }

    /**
     * Returns the ID of the winning player.
     * @return the winner ID, or null if no winner
     */
    public String getWinnerId() {
        return winnerId;
    }

    /**
     * Returns the final ranking of all players.
     * @return list of ranking entries
     */
    public List<RankingEntry> getRanking() {
        return ranking;
    }
}
