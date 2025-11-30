package mci.dibse.crazylabyrinth.gameserver.idea.domain.model;

import lombok.Getter;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.exception.GameDomainException;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.enums.TileShape;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.Direction;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Represents a tile on the Crazy Labyrinth game board.
 * <p>
 * Stores tile shape, fixed status, treasure, entrances, and bonus. Provides logic for
 * validating entrances, removing bonuses, and checking exits in a given direction.
 * </p>
 */
@Getter
public class Tile {
    /** The shape of the tile (L, I, T, etc.). */
    private final TileShape shape;
    /** Whether the tile is fixed and cannot be moved. */
    private final boolean isFixed;
    /** The treasure on the tile, if any. */
    private final Treasure treasure;
    /** The set of entrances (directions) for the tile. */
    private Set<Direction> entrances;
    /** The bonus on the tile, if any. */
    private Bonus bonus;

    /**
     * Constructs a tile with the specified shape, entrances, treasure, bonus, and fixed status.
     * @param shape the shape of the tile
     * @param initialEntrances the initial entrances (directions)
     * @param treasure the treasure on the tile
     * @param bonus the bonus on the tile
     * @param isFixed whether the tile is fixed
     */
    public Tile(TileShape shape, List<Direction> initialEntrances, Treasure treasure, Bonus bonus, boolean isFixed) {
        this.shape = shape;
        this.treasure = treasure;
        this.bonus = bonus;
        this.isFixed = isFixed;
        setEntrances(initialEntrances);
    }

    /**
     * Sets the entrances for the tile, validating against the tile's shape.
     * @param newEntrances the new entrances (directions)
     * @throws GameDomainException.InvalidPushException if entrances do not match the shape
     */
    public void setEntrances(List<Direction> newEntrances) {
        if (!shape.isValidOrientation(newEntrances)) {
            throw new GameDomainException.InvalidPushException("These entrances do not match the tile's shape!");
        }
        this.entrances = new HashSet<>(newEntrances);
    }

    /**
     * Removes the bonus from the tile.
     */
    public void removeBonus() {
        this.bonus = null;
    }

    /**
     * Checks if the tile has an exit in the specified direction.
     * @param dir the direction to check
     * @return true if the tile has an exit in the direction, false otherwise
     */
    public boolean hasExit(Direction dir) {
        return entrances.contains(dir);
    }
}