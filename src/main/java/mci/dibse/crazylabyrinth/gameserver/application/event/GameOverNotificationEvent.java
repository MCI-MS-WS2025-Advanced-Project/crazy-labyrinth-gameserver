package mci.dibse.crazylabyrinth.gameserver.application.event;

import mci.dibse.crazylabyrinth.gameserver.application.model.RankingEntry;
import java.util.List;

/**
 * Application event fired when the game ends and game over notification needs to be sent.
 * Contains ranking information which is calculated at the application layer.
 * <p>
 * Refactored to hold game over data directly instead of using a wrapper class,
 * making it consistent with other application events like LobbyStateChangedEvent.
 * </p>
 * <p>
 * Note: winnerName was removed as it was never used - only winnerId is needed.
 * </p>
 */
public class GameOverNotificationEvent extends ApplicationEvent {

    private final String winnerId;
    private final List<RankingEntry> ranking;

    /**
     * Constructs a GameOverNotificationEvent with game over data.
     * @param winnerId the ID of the winning player (may be null if no winner)
     * @param ranking the final ranking of all players
     */
    public GameOverNotificationEvent(String winnerId, List<RankingEntry> ranking) {
        super();
        this.winnerId = winnerId;
        this.ranking = ranking;
    }

    /**
     * Gets the winner's player ID.
     * @return the winner ID, or null if no winner
     */
    public String getWinnerId() {
        return winnerId;
    }

    /**
     * Gets the final ranking.
     * @return list of ranking entries
     */
    public List<RankingEntry> getRanking() {
        return ranking;
    }
}

