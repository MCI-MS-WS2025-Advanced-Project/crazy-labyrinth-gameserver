package mci.dibse.crazylabyrinth.gameserver.presentation.dto.model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RankingEntryDTO {
    private String playerId;
    private int rank;
    private int score;
    private PlayerGameStatsDTO stats;
}
