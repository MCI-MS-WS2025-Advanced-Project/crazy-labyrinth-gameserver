package mci.dibse.crazylabyrinth.gameserver.application.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RankingEntry {
    private String playerId;
    private int rank;
    private int score;
    private PlayerGameStats stats;
}
