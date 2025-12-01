package mci.dibse.crazylabyrinth.gameserver.domain.model;

import lombok.Getter;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.shared.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.shared.model.PushActionInfo;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.Direction;

import java.util.*;

/**
 * Represents the game board, containing both state and behavior.
 * Handles tile shifting, validation, and board state management.
 */
public class Board {

    /** The tiles on the board. */
    private final Tile[][] tiles;
    /** Number of rows in the board. */
    private final int rows;
    /** Number of columns in the board. */
    private final int cols;
    /** The spare tile owned by the board. */
    private Tile spareTile;
    /** Information about the last push action performed. */
    private PushActionInfo lastPush;

    /**
     * Constructs a Board instance with the given tiles and spare tile.
     * @param tiles the 2D array of tiles representing the board
     * @param spareTile the spare tile
     */
    public Board(Tile[][] tiles, Tile spareTile) {
        this.tiles = tiles;
        this.rows = tiles.length;
        this.cols = tiles[0].length;
        this.spareTile = spareTile;
    }

    // Getters

    public Tile[][] getTiles() {
        return tiles;
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public Tile getSpareTile() {
        return spareTile;
    }

    public PushActionInfo getLastPush() {
        return lastPush;
    }

    /**
     * Executes the standard shift mechanic, enforcing game rules.
     * @param index the row or column index to shift
     * @param direction the direction to shift
     * @param spareTileOrientation the new orientation for the spare tile
     * @return the overflow tile after the shift
     */
    public Tile shift(int index, Direction direction, List<Direction> spareTileOrientation) {
        validateShift(index, direction);
        return executeShift(index, direction, spareTileOrientation);
    }

    /**
     * Executes the push fixed bonus mechanic, bypassing fixed row/col check.
     * @param index the row or column index to shift
     * @param direction the direction to shift
     * @param spareTileOrientation the new orientation for the spare tile
     * @return the overflow tile after the shift
     */
    public Tile shiftForce(int index, Direction direction, List<Direction> spareTileOrientation) {
        validateBoundsForShift(index, direction);
        return executeShift(index, direction, spareTileOrientation);
    }

    /**
     * Checks if a shift move is physically possible according to standard rules.
     * @param index the row or column index
     * @param direction the direction to shift
     * @return true if the shift is allowed, false otherwise
     */
    public boolean canShift(int index, Direction direction) {
        boolean isRowMove = (direction == Direction.LEFT || direction == Direction.RIGHT);
        boolean isColMove = (direction == Direction.UP || direction == Direction.DOWN);

        if (isRowMove) return index >= 0 && index < rows && index % 2 != 0;
        if (isColMove) return index >= 0 && index < cols && index % 2 != 0;
        return false;
    }

    /**
     * Returns the tile at the given coordinates.
     * @param cords the coordinates
     * @return the tile at the specified location
     */
    public Tile getTileAt(Coordinates cords) {
        validateBounds(cords);
        return tiles[cords.y()][cords.x()];
    }

    /**
     * Executes the shift operation and updates the board state.
     * @param index the row or column index
     * @param direction the direction to shift
     * @param spareTileOrientation the new orientation for the spare tile
     * @return the overflow tile
     */
    private Tile executeShift(int index, Direction direction, List<Direction> spareTileOrientation) {
        this.spareTile.rotateToOrientation(spareTileOrientation);

        this.spareTile = switch (direction) {
            case RIGHT -> shiftRowRight(index);
            case LEFT  -> shiftRowLeft(index);
            case DOWN  -> shiftColDown(index);
            case UP    -> shiftColUp(index);
        };

        this.lastPush = new PushActionInfo(index, direction);

        return this.spareTile;
    }

    /**
     * Validates a shift move according to game rules.
     * @param index the row or column index
     * @param dir the direction to shift
     */
    private void validateShift(int index, Direction dir) {
        if (!canShift(index, dir)) {
            throw new GameException.InvalidPushException("This row/column is fixed or out of bounds.");
        }
        if (lastPush != null && lastPush.isReverseOf(index, dir)) {
            throw new GameException.InvalidPushException("Cannot immediately reverse the previous move.");
        }
    }

    /**
     * Validates bounds for a shift move, ignoring fixed row/col rules.
     * @param index the row or column index
     * @param dir the direction to shift
     */
    private void validateBoundsForShift(int index, Direction dir) {
        boolean isRowMove = (dir == Direction.LEFT || dir == Direction.RIGHT);
        int max = isRowMove ? rows : cols;

        if (index < 0 || index >= max) {
            throw new GameException.InvalidPushException("Index out of bounds");
        }
    }

    /**
     * Shifts a row to the right.
     * @param row the row index
     * @return the overflow tile
     */
    private Tile shiftRowRight(int row) {
        Tile overflow = tiles[row][cols - 1];
        System.arraycopy(tiles[row], 0, tiles[row], 1, cols - 1);
        tiles[row][0] = this.spareTile;
        return overflow;
    }

    /**
     * Shifts a row to the left.
     * @param row the row index
     * @return the overflow tile
     */
    private Tile shiftRowLeft(int row) {
        Tile overflow = tiles[row][0];
        System.arraycopy(tiles[row], 1, tiles[row], 0, cols - 1);
        tiles[row][cols - 1] = this.spareTile;
        return overflow;
    }

    /**
     * Shifts a column down.
     * @param col the column index
     * @return the overflow tile
     */
    private Tile shiftColDown(int col) {
        Tile overflow = tiles[rows - 1][col];
        for (int r = rows - 1; r > 0; r--) {
            tiles[r][col] = tiles[r - 1][col];
        }
        tiles[0][col] = this.spareTile;
        return overflow;
    }

    /**
     * Shifts a column up.
     * @param col the column index
     * @return the overflow tile
     */
    private Tile shiftColUp(int col) {
        Tile overflow = tiles[0][col];
        for (int r = 0; r < rows - 1; r++) {
            tiles[r][col] = tiles[r + 1][col];
        }
        tiles[rows - 1][col] = this.spareTile;
        return overflow;
    }

    /**
     * Validates that the given coordinates are within board bounds.
     * @param c the coordinates
     */
    private void validateBounds(Coordinates c) {
        if (c.x() < 0 || c.x() >= cols || c.y() < 0 || c.y() >= rows) {
            throw new IndexOutOfBoundsException("Coordinate off board");
        }
    }
}