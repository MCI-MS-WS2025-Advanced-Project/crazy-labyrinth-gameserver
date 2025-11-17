package mci.dibse.crazylabyrinth.gameserver.message.event;

import java.util.List;
import java.util.Objects;
import mci.dibse.crazylabyrinth.gameserver.model.RankingEntry;
import mci.dibse.crazylabyrinth.gameserver.model.enums.EventType;

public class GameOverEvent extends Event {
    private String winnerId;
    private List<RankingEntry> ranking;

    public GameOverEvent() {
        super(null);
    }

    public GameOverEvent(String winnerId, List<RankingEntry> ranking) {
        super(EventType.GAME_OVER);
        this.winnerId = winnerId;
        this.ranking = ranking;
    }

    public String getWinnerId() {
        return winnerId;
    }

    public void setWinnerId(String winnerId) {
        this.winnerId = winnerId;
    }

    public List<RankingEntry> getRanking() {
        return ranking;
    }

    public void setRanking(List<RankingEntry> ranking) {
        this.ranking = ranking;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        GameOverEvent that = (GameOverEvent) o;
        return Objects.equals(winnerId, that.winnerId) &&
               Objects.equals(ranking, that.ranking);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), winnerId, ranking);
    }

    @Override
    public String toString() {
        return "GameOverEvent{" +
               "winnerId='" + winnerId + '\'' +
               ", ranking=" + ranking +
               ", type=" + getType() +
               '}';
    }
}

