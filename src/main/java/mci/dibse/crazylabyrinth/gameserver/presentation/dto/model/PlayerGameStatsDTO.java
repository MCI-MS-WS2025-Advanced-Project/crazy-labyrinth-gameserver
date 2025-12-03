package mci.dibse.crazylabyrinth.gameserver.presentation.dto.model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PlayerGameStatsDTO {
    private int stepsTaken;
    private int tilesPushed;
    private int treasuresCollected;
}
