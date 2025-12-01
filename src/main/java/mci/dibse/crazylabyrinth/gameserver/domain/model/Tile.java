package mci.dibse.crazylabyrinth.gameserver.domain.model;

import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.TileShape;
import mci.dibse.crazylabyrinth.gameserver.shared.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.Direction;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Represents a tile on the Crazy Labyrinth game board.
 * <p>
 * Stores tile shape, fixed status, treasure, entrances, and bonus. Provides logic for
 * validating entrances, removing bonuses, and checking exits in a given direction.
 * Returns unmodifiable collections to protect internal state.
 * </p>
 */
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
        rotateToOrientation(initialEntrances);
    }

    /**
     * Rotates the tile to a new orientation by setting its entrances.
     * This is a domain operation used when pushing the spare tile into the board.
     * @param newEntrances the new entrances (directions) for the rotated tile
     * @throws GameException.InvalidPushException if entrances do not match the shape
     */
    public void rotateToOrientation(List<Direction> newEntrances) {
        if (!shape.isValidOrientation(newEntrances)) {
            throw new GameException.InvalidPushException("These entrances do not match the tile's shape!");
        }
        this.entrances = new HashSet<>(newEntrances);
    }

    /**
     * Removes the bonus from the tile.
     */
    public void removeBonus() {
        this.bonus = null;
    }

    // Getters

    public TileShape getShape() {
        return shape;
    }

    public boolean isFixed() {
        return isFixed;
    }

    public Treasure getTreasure() {
        return treasure;
    }

    /**
     * Gets an unmodifiable view of the tile's entrances.
     * @return unmodifiable set of directions
     */
    public Set<Direction> getEntrances() {
        return Collections.unmodifiableSet(entrances);
    }

    public Bonus getBonus() {
        return bonus;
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