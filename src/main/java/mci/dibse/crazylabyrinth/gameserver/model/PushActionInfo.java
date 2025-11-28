package mci.dibse.crazylabyrinth.gameserver.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import mci.dibse.crazylabyrinth.gameserver.model.enums.Direction;

@Data
@AllArgsConstructor
public class PushActionInfo {
    private int rowOrColIndex;
    private Direction direction;
}
