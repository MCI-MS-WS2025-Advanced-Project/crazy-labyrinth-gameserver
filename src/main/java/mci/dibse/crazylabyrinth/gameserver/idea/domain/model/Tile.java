package mci.dibse.crazylabyrinth.gameserver.idea.domain.model;

import lombok.Getter;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.exception.GameDomainException;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.enums.TileShape;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.Direction;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
public class Tile {
    private final TileShape shape;
    private final boolean isFixed;
    private final Treasure treasure;

    private Set<Direction> entrances;
    private Bonus bonus;


    public Tile(TileShape shape, List<Direction> initialEntrances, Treasure treasure, Bonus bonus, boolean isFixed) {
        this.shape = shape;
        this.treasure = treasure;
        this.bonus = bonus;
        this.isFixed = isFixed;
        setEntrances(initialEntrances);
    }

    public void setEntrances(List<Direction> newEntrances) {
        if (!shape.isValidOrientation(newEntrances)) {
            throw new GameDomainException.InvalidPushException("These entrances do not match the tile's shape!");
        }

        this.entrances = new HashSet<>(newEntrances);
    }

    public void removeBonus() {
        this.bonus = null;
    }

    public boolean hasExit(Direction dir) {
        return entrances.contains(dir);
    }
}