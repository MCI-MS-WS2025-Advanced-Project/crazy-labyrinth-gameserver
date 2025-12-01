package mci.dibse.crazylabyrinth.gameserver.application.dto.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import mci.dibse.crazylabyrinth.gameserver.shared.model.PushActionInfo;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GameBoardDTO {
    private int rows;
    private int cols;
    private TileDTO[][] tiles;
    private TileDTO spareTile;
    private PushActionInfo lastPush;
}
