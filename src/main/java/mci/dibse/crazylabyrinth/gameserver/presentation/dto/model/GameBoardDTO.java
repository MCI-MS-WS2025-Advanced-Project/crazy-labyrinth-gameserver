package mci.dibse.crazylabyrinth.gameserver.presentation.dto.model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class GameBoardDTO {
    private int rows;
    private int cols;
    private TileDTO[][] tiles;
    private TileDTO spareTile;
    private PushActionInfoDTO lastPush;
}
