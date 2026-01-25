package mci.dibse.crazylabyrinth.gameserver.domain.model;

import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.TileShape;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Domain entity representing a single tile on the Crazy Labyrinth game board.
 * <p>
 * An immutable tile that stores its shape, fixed status, treasure content, entrance configuration,
 * and bonus content. Provides logic for validating entrance orientations, managing bonuses,
 * and checking available exits in given directions.
 * </p>
 */
public class Tile {
    /**
     * The shape of this tile (L-shaped, T-shaped, or I-shaped).
     */
    private final TileShape shape;

    /**
     * Whether this tile is fixed to the board and cannot be moved during shifting operations.
     */
    private final boolean isFixed;

    /**
     * The treasure contained on this tile, if any. Null if the tile has no treasure.
     */
    private Treasure treasure;

    /**
     * The set of directions representing the tile's current entrance configuration.
     */
    private Set<Direction> entrances;

    /**
     * The bonus contained on this tile, if any. Null if the tile has no bonus.
     */
    private Bonus bonus;

    /**
     * Constructs a tile with the specified properties.
     * <p>
     * The initial entrances are validated against the tile's shape to ensure compatibility.
     * </p>
     * @param shape the shape of the tile
     * @param initialEntrances the initial entrance directions for this tile
     * @param treasure the treasure on this tile, or null
     * @param bonus the bonus on this tile, or null
     * @param isFixed whether this tile is fixed and immovable
     * @throws GameException.InvalidPushException if entrances do not match the shape
     */
    public Tile(TileShape shape, List<Direction> initialEntrances, Treasure treasure, Bonus bonus, boolean isFixed) {
        this.shape = shape;
        this.treasure = treasure;
        this.bonus = bonus;
        this.isFixed = isFixed;
        rotateToOrientation(initialEntrances);
    }
    /**
     * Rotates the tile 90 degrees clockwise.
     * <p>
     * It calculates the new entrance positions based on a standard clockwise rotation
     * (UP -> RIGHT -> DOWN -> LEFT) and updates the tile's orientation.
     * </p>
     */
    public void rotateClockwise() {
        List<Direction> newEntrances = new java.util.ArrayList<>();

        for (Direction dir : this.entrances) {
            newEntrances.add(getNextClockwiseDirection(dir));
        }

        rotateToOrientation(newEntrances);
    }

    /**
     * Helper method to map a direction to its 90-degree clockwise counterpart.
     */
    private Direction getNextClockwiseDirection(Direction dir) {
        return switch (dir) {
            case UP -> Direction.RIGHT;
            case RIGHT -> Direction.DOWN;
            case DOWN -> Direction.LEFT;
            case LEFT -> Direction.UP;
        };
    }

    /**
     * Rotates this tile to a new orientation by updating its entrance configuration.
     * <p>
     * This is a domain operation invoked when the spare tile is pushed into the board
     * to establish its connectivity with adjacent tiles.
     * </p>
     * @param newEntrances the new entrance directions for this tile
     * @throws GameException.InvalidPushException if the entrances do not form a valid orientation for this tile's shape
     */
    public void rotateToOrientation(List<Direction> newEntrances) {
        if (!shape.isValidOrientation(newEntrances)) {
            throw new GameException.InvalidPushException("These entrances do not match the tile's shape!");
        }
        this.entrances = new HashSet<>(newEntrances);
    }

    /**
     * Removes the bonus from this tile.
     */
    public void removeBonus() {
        this.bonus = null;
    }

    /**
     * Removes the treasure from this tile.
     */
    public void removeTreasure() {
        this.treasure = null;
    }

    /**
     * Returns the shape of this tile.
     * @return the tile shape
     */
    public TileShape getShape() {
        return shape;
    }

    /**
     * Checks whether this tile is fixed and immovable.
     * @return true if the tile is fixed, false if it is movable
     */
    public boolean isFixed() {
        return isFixed;
    }

    /**
     * Returns the treasure on this tile, if any.
     * @return the treasure, or null if the tile has no treasure
     */
    public Treasure getTreasure() {
        return treasure;
    }

    /**
     * Returns an unmodifiable view of this tile's entrance directions.
     * @return an immutable set of the entrance directions
     */
    public Set<Direction> getEntrances() {
        return Collections.unmodifiableSet(entrances);
    }

    /**
     * Returns the bonus on this tile, if any.
     * @return the bonus, or null if the tile has no bonus
     */
    public Bonus getBonus() {
        return bonus;
    }

    /**
     * Checks if this tile has an exit in the specified direction.
     * @param dir the direction to check
     * @return true if the tile has an entrance/exit in the given direction, false otherwise
     */
    public boolean hasExit(Direction dir) {
        return entrances.contains(dir);
    }

    /**
     * Creates a copy of this tile with a different fixed status.
     * <p>
     * Used when tiles are moved to different positions during board shifts,
     * particularly after a PUSH_FIXED bonus, to ensure the isFixed property
     * reflects the tile's new position rather than its original position.
     * </p>
     * @param newIsFixed the new fixed status for the copied tile
     * @return a new Tile instance with the same properties except for isFixed
     */
    public Tile withFixedStatus(boolean newIsFixed) {
        return new Tile(this.shape, List.copyOf(this.entrances), this.treasure, this.bonus, newIsFixed);
    }
}