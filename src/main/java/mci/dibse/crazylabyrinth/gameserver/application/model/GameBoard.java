package mci.dibse.crazylabyrinth.gameserver.application.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import mci.dibse.crazylabyrinth.gameserver.domain.model.PushActionInfo;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Tile;

/**
 * Represents the game board in the application layer.
 * Contains information about the board dimensions, tiles, spare tile, and last push action.
 */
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
