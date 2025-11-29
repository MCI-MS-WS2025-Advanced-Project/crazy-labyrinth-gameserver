package mci.dibse.crazylabyrinth.gameserver.idea.application.dto.model;

import lombok.Data;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.Bonus;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.enums.TileShape;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.Direction;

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
