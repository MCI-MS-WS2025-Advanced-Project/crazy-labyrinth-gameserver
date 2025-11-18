package mci.dibse.crazylabyrinth.gameserver.model;

import java.util.Objects;

public class RankingEntry {
    private String playerId;
    private int rank;
    private int score;
    private PlayerGameStats stats;

    public RankingEntry() {
    }

    public RankingEntry(String playerId, int rank, int score, PlayerGameStats stats) {
        this.playerId = playerId;
        this.rank = rank;
        this.score = score;
        this.stats = stats;
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public PlayerGameStats getStats() {
        return stats;
    }

    public void setStats(PlayerGameStats stats) {
        this.stats = stats;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RankingEntry that = (RankingEntry) o;
        return rank == that.rank &&
               score == that.score &&
               Objects.equals(playerId, that.playerId) &&
               Objects.equals(stats, that.stats);
    }

    @Override
    public int hashCode() {
        return Objects.hash(playerId, rank, score, stats);
    }

    @Override
    public String toString() {
        return "RankingEntry{" +
               "playerId='" + playerId + '\'' +
               ", rank=" + rank +
               ", score=" + score +
               ", stats=" + stats +
               '}';
    }
}