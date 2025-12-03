package mci.dibse.crazylabyrinth.gameserver.application.dto.game;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import mci.dibse.crazylabyrinth.gameserver.domain.model.PushActionInfo;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GameBoard {
    private int rows;
    private int cols;
    private Tile[][] tiles;
    private Tile spareTile;
    private PushActionInfo lastPush;
}
