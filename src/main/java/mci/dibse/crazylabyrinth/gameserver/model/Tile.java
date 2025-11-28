package mci.dibse.crazylabyrinth.gameserver.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import mci.dibse.crazylabyrinth.gameserver.model.enums.Direction;

@Data
@AllArgsConstructor
public class Tile {
    private List<Direction> entrances;
    private Treasure treasure;
    private Bonus bonus;
    private boolean isFixed;
}