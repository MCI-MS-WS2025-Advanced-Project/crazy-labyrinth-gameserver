package mci.dibse.crazylabyrinth.gameserver.application.event;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.application.dto.RankingEntry;

import java.util.List;

/**
 * Application event fired when the game ends and game over notification needs to be sent.
 * Contains ranking information which is calculated at the application layer.
 */
public class GameOverNotificationEvent extends ApplicationEvent {

    private final Player winner;
    private final List<RankingEntry> ranking;

    public GameOverNotificationEvent(Player winner, List<RankingEntry> ranking) {
        super();
        this.winner = winner;
        this.ranking = ranking;
    }

    public Player getWinner() {
        return winner;
    }

    public List<RankingEntry> getRanking() {
        return ranking;
    }
}

