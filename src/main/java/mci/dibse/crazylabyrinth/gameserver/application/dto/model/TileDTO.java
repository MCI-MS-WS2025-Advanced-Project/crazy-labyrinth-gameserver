package mci.dibse.crazylabyrinth.gameserver.application.dto.model;

import lombok.Data;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Bonus;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.TileShape;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;

import java.util.Set;

import lombok.AllArgsConstructor;

@Data
@AllArgsConstructor
public class TileDTO {
    private final TileShape shape;
    private final boolean isFixed;
    private final Treasure treasure;
    private final Bonus bonus;
    private Set<Direction> entrances;
}
