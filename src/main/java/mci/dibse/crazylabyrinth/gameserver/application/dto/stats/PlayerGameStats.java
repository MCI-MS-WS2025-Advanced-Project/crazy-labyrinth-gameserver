package mci.dibse.crazylabyrinth.gameserver.application.dto.stats;

import lombok.Data;

@Data
public class PlayerGameStats {
    private int stepsTaken;
    private int tilesPushed;
    private int treasuresCollected;
}
