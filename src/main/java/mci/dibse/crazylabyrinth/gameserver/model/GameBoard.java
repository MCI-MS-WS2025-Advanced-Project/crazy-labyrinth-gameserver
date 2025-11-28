package mci.dibse.crazylabyrinth.gameserver.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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
