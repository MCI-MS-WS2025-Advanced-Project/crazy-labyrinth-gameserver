package mci.dibse.crazylabyrinth.gameserver.domain.model;

import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;

import java.util.*;

/**
 * Domain entity representing the game board containing tiles and game state.
 * <p>
 * Encapsulates board state (tiles, spare tile, last push action) and provides business logic
 * for tile shifting operations. Enforces game rules including immutability constraints for fixed tiles
 * and prevention of immediate move reversals.
 * </p>
 */
public class Board {

    /**
     * The 2D grid of tiles representing the board layout.
     * Not final because tile objects may be replaced when isFixed status needs updating.
     */
    private Tile[][] tiles;

    /**
     * Number of rows in the board.
     */
    private final int rows;

    /**
     * Number of columns in the board.
     */
    private final int cols;

    /**
     * The spare tile that can be pushed into the board to shift rows or columns.
     */
    private Tile spareTile;

    /**
     * Information about the most recent push action, used to prevent immediate reversals.
     */
    private PushActionInfo lastPush;

    /**
     * Constructs a Board instance with the specified tiles and spare tile.
     * @param tiles the 2D array of tiles representing the board layout
     * @param spareTile the initial spare tile available for pushing
     */
    public Board(Tile[][] tiles, Tile spareTile) {
        this.tiles = tiles;
        this.rows = tiles.length;
        this.cols = tiles[0].length;
        this.spareTile = spareTile;
    }

    /**
     * Returns the 2D array of tiles on the board.
     * @return the tile grid
     */
    public Tile[][] getTiles() {
        return tiles;
    }

    /**
     * Returns the number of rows on the board.
     * @return the row count
     */
    public int getRows() {
        return rows;
    }

    /**
     * Returns the number of columns on the board.
     * @return the column count
     */
    public int getCols() {
        return cols;
    }

    /**
     * Returns the current spare tile.
     * @return the spare tile
     */
    public Tile getSpareTile() {
        return spareTile;
    }

    /**
     * Returns information about the last push action performed.
     * @return the last push action info, or null if no push has been executed
     */
    public PushActionInfo getLastPush() {
        return lastPush;
    }

    /**
     * Executes a standard tile shift operation, enforcing game rules.
     * <p>
     * Validates that the shift is legal (non-fixed row/column, not reversing the previous move),
     * rotates the spare tile to the specified orientation, shifts tiles, and tracks the action.
     * </p>
     * @param index the row or column index to shift
     * @param direction the direction to shift (LEFT, RIGHT, UP, or DOWN)
     * @return the tile that overflowed from the opposite end of the shift
     * @throws GameException.InvalidPushException if the shift violates game rules
     */
    public Tile shift(int index, Direction direction) {
        validateShift(index, direction);
        return executeShift(index, direction);
    }

    /**
     * Executes a forced tile shift, bypassing fixed row/column restrictions.
     * <p>
     * Used by the PUSH_FIXED bonus to allow shifting of normally immovable rows/columns.
     * Validates that the row/column is not at the board edge (where home positions are located).
     * After the shift, updates all tile isFixed states to reflect their new positions.
     * </p>
     * @param index the row or column index to shift
     * @param direction the direction to shift (LEFT, RIGHT, UP, or DOWN)
     * @return the tile that overflowed from the opposite end of the shift
     * @throws GameException.InvalidPushException if the index is out of bounds or at a home position edge
     */
    public Tile shiftForce(int index, Direction direction) {
        validateBoundsAndHomePositionsForShift(index, direction);
        Tile overflow = executeShift(index, direction);
        updateTileFixedStates();
        return overflow;
    }

    /**
     * Checks if a shift move is legal according to standard game rules.
     * <p>
     * Validates that only movable rows/columns (odd indices) can be shifted,
     * and that the index is within board bounds.
     * </p>
     * @param index the row or column index
     * @param direction the direction to shift (LEFT, RIGHT, UP, or DOWN)
     * @return true if the shift is allowed, false if the row/column is fixed or out of bounds
     */
    public boolean canShift(int index, Direction direction) {
        boolean isRowMove = (direction == Direction.LEFT || direction == Direction.RIGHT);
        boolean isColMove = (direction == Direction.UP || direction == Direction.DOWN);

        if (isRowMove) return index >= 0 && index < rows && index % 2 != 0;
        if (isColMove) return index >= 0 && index < cols && index % 2 != 0;
        return false;
    }

    /**
     * Retrieves the tile at the specified board coordinates.
     * @param cords the coordinates to retrieve
     * @return the tile at the specified location
     * @throws IndexOutOfBoundsException if the coordinates are outside board bounds
     */
    public Tile getTileAt(Coordinates cords) {
        validateBounds(cords);
        return tiles[cords.row()][cords.column()];
    }

    /**
     * Performs the actual shift operation, updating board and spare tile state.
     * <p>
     * Rotates the spare tile to the specified orientation, shifts all tiles in the
     * specified direction, records the push action, and returns the overflow tile.
     * </p>
     * @param index the row or column index to shift
     * @param direction the direction to shift (LEFT, RIGHT, UP, or DOWN)
     * @return the tile that overflowed from the shift
     */
    private Tile executeShift(int index, Direction direction) {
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
     * Validates a shift move against standard game rules.
     * <p>
     * Checks that the row/column is movable (not fixed) and that the move does not
     * immediately reverse the previous push action.
     * </p>
     * @param index the row or column index
     * @param dir the direction to shift
     * @throws GameException.InvalidPushException if the move violates game rules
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
     * Validates that a shift index is within board bounds and not at a home position edge.
     * <p>
     * Prevents shifting rows/columns at the board edges (0 and max-1) where player home
     * positions are located at the corners. Allows forced shifts to bypass the odd/even
     * immutability constraint for interior rows/columns.
     * </p>
     * @param index the row or column index
     * @param dir the direction to shift
     * @throws GameException.InvalidPushException if the index is out of bounds or at a home position edge
     */
    private void validateBoundsAndHomePositionsForShift(int index, Direction dir) {
        boolean isRowMove = (dir == Direction.LEFT || dir == Direction.RIGHT);
        int max = isRowMove ? rows : cols;

        if (index < 0 || index >= max) {
            throw new GameException.InvalidPushException("Index out of bounds");
        }

        // Prevent shifting edge rows/columns where home positions are located
        if (index == 0 || index == max - 1) {
            throw new GameException.InvalidPushException(
                "Cannot shift edge rows/columns containing home positions"
            );
        }
    }

    /**
     * Shifts the specified row to the right by one position.
     * <p>
     * The rightmost tile overflows, and the spare tile is placed at the left.
     * </p>
     * @param row the row index to shift
     * @return the tile that overflowed from the right
     */
    private Tile shiftRowRight(int row) {
        Tile overflow = tiles[row][cols - 1];
        System.arraycopy(tiles[row], 0, tiles[row], 1, cols - 1);
        tiles[row][0] = this.spareTile;
        return overflow;
    }

    /**
     * Shifts the specified row to the left by one position.
     * <p>
     * The leftmost tile overflows, and the spare tile is placed at the right.
     * </p>
     * @param row the row index to shift
     * @return the tile that overflowed from the left
     */
    private Tile shiftRowLeft(int row) {
        Tile overflow = tiles[row][0];
        System.arraycopy(tiles[row], 1, tiles[row], 0, cols - 1);
        tiles[row][cols - 1] = this.spareTile;
        return overflow;
    }

    /**
     * Shifts the specified column down by one position.
     * <p>
     * The bottommost tile overflows, and the spare tile is placed at the top.
     * </p>
     * @param col the column index to shift
     * @return the tile that overflowed from the bottom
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
     * Shifts the specified column up by one position.
     * <p>
     * The topmost tile overflows, and the spare tile is placed at the bottom.
     * </p>
     * @param col the column index to shift
     * @return the tile that overflowed from the top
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
     * @param c the coordinates to validate
     * @throws IndexOutOfBoundsException if the coordinates are outside the board
     */
    private void validateBounds(Coordinates c) {
        if (c.column() < 0 || c.column() >= cols || c.row() < 0 || c.row() >= rows) {
            throw new IndexOutOfBoundsException("Coordinate off board");
        }
    }

    /**
     * Updates the isFixed status of all tiles on the board to match their current positions.
     * <p>
     * This method is called after a forced shift (PUSH_FIXED bonus) to ensure that tiles
     * have the correct isFixed property based on their new position rather than their
     * original position. A position is fixed if both row and column indices are even.
     * </p>
     * <p>
     * Since Tile objects are immutable with a final isFixed field, this method creates
     * new Tile instances with the correct isFixed value when necessary.
     * </p>
     */
    private void updateTileFixedStates() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                boolean shouldBeFixed = isPositionFixed(r, c);
                Tile currentTile = tiles[r][c];

                if (currentTile.isFixed() != shouldBeFixed) {
                    tiles[r][c] = currentTile.withFixedStatus(shouldBeFixed);
                }
            }
        }
    }

    /**
     * Determines if a board position should have a fixed tile.
     * <p>
     * A position is fixed if both the row and column indices are even.
     * This matches the standard Crazy Labyrinth board layout where fixed
     * positions form a grid at even coordinates.
     * </p>
     * @param row the row index
     * @param col the column index
     * @return true if the position should have a fixed tile, false otherwise
     */
    private boolean isPositionFixed(int row, int col) {
        return row % 2 == 0 && col % 2 == 0;
    }
}