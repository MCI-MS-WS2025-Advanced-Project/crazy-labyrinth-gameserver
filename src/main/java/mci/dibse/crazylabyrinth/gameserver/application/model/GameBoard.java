package mci.dibse.crazylabyrinth.gameserver.application.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import mci.dibse.crazylabyrinth.gameserver.domain.model.PushActionInfo;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Tile;

/**
 * Application layer GameBoard DTO.
 * Phase 3: Now uses domain Tile directly instead of application Tile wrapper.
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
