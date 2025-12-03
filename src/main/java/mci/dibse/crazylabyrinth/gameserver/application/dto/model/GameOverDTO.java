package mci.dibse.crazylabyrinth.gameserver.application.dto.model;

import mci.dibse.crazylabyrinth.gameserver.application.dto.RankingEntry;

import java.util.List;

/**
 * Data Transfer Object representing game over information.
 * Used as a boundary between application and infrastructure layers.
 */
public class GameOverDTO {

    private String winnerId;
    private String winnerName;
    private List<RankingEntry> ranking;

    public GameOverDTO() {
    }

    public GameOverDTO(String winnerId, String winnerName, List<RankingEntry> ranking) {
        this.winnerId = winnerId;
        this.winnerName = winnerName;
        this.ranking = ranking;
    }

    public String getWinnerId() {
        return winnerId;
    }

    public void setWinnerId(String winnerId) {
        this.winnerId = winnerId;
    }

    public String getWinnerName() {
        return winnerName;
    }

    public void setWinnerName(String winnerName) {
        this.winnerName = winnerName;
    }

    public List<RankingEntry> getRanking() {
        return ranking;
    }

    public void setRanking(List<RankingEntry> ranking) {
        this.ranking = ranking;
    }
}

