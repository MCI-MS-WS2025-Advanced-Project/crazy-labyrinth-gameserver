package mci.dibse.crazylabyrinth.gameserver.idea.domain.model;

import lombok.Getter;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.exception.GameDomainException;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.PushActionInfo;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.Direction;

import java.util.*;

/**
 * RICH DOMAIN ENTITY
 * Contains both state AND behavior.
 * Validation logic is internal.
 */
public class Board {

    @Getter
    private final Tile[][] tiles;
    @Getter
    private final int rows;
    @Getter
    private final int cols;

    // Getters for State snapshotting (Immutable or copied views ideally)
    // The Board owns the spare tile
    @Getter
    private Tile spareTile;

    @Getter
    private PushActionInfo lastPush;

    // Constructor is package-private or protected; use the Factory to create.
    public Board(Tile[][] tiles, Tile spareTile) {
        this.tiles = tiles;
        this.rows = tiles.length;
        this.cols = tiles[0].length;
        this.spareTile = spareTile;
    }

    // --- DOMAIN BEHAVIOR (The "Business Logic") ---

    /**
     * Executes the standard "Shift" mechanic.
     * Enforces all game rules (fixed rows, reverse moves).
     */
    public Tile shift(int index, Direction direction, List<Direction> spareTileOrientation) {
        validateShift(index, direction);
        return executeShift(index, direction, spareTileOrientation);
    }

    /**
     * Executes the "Push Fixed" Bonus mechanic.
     * Bypasses the "Fixed Row/Col" check, but still checks array bounds.
     */
    public Tile shiftForce(int index, Direction direction, List<Direction> spareTileOrientation) {
        validateBoundsForShift(index, direction);
        return executeShift(index, direction, spareTileOrientation);
    }

    /**
     * Self-contained validation logic.
     * Checks if the move is physically possible according to standard rules.
     */
    public boolean canShift(int index, Direction direction) {
        boolean isRowMove = (direction == Direction.LEFT || direction == Direction.RIGHT);
        boolean isColMove = (direction == Direction.UP || direction == Direction.DOWN);

        if (isRowMove) return index >= 0 && index < rows && index % 2 != 0;
        if (isColMove) return index >= 0 && index < cols && index % 2 != 0;
        return false;
    }

    public Tile getTileAt(Coordinates cords) {
        validateBounds(cords);
        return tiles[cords.getY()][cords.getX()];
    }

    // --- INTERNAL LOGIC (Private, encapsulated) ---

    private Tile executeShift(int index, Direction direction, List<Direction> spareTileOrientation) {
        this.spareTile.setEntrances(spareTileOrientation);

        this.spareTile = switch (direction) {
            case RIGHT -> shiftRowRight(index);
            case LEFT  -> shiftRowLeft(index);
            case DOWN  -> shiftColDown(index);
            case UP    -> shiftColUp(index);
        };

        this.lastPush = new PushActionInfo(index, direction);

        return this.spareTile;
    }

    private void validateShift(int index, Direction dir) {
        if (!canShift(index, dir)) {
            throw new GameDomainException.InvalidPushException("This row/column is fixed or out of bounds.");
        }
        if (lastPush != null && lastPush.isReverseOf(index, dir)) {
            throw new GameDomainException.InvalidPushException("Cannot immediately reverse the previous move.");
        }
    }

    private void validateBoundsForShift(int index, Direction dir) {
        boolean isRowMove = (dir == Direction.LEFT || dir == Direction.RIGHT);
        int max = isRowMove ? rows : cols;

        if (index < 0 || index >= max) {
            throw new GameDomainException.InvalidPushException("Index out of bounds");
        }
    }

    private Tile shiftRowRight(int row) {
        Tile overflow = tiles[row][cols - 1];
        System.arraycopy(tiles[row], 0, tiles[row], 1, cols - 1);
        tiles[row][0] = this.spareTile;
        return overflow;
    }

    private Tile shiftRowLeft(int row) {
        Tile overflow = tiles[row][0];
        System.arraycopy(tiles[row], 1, tiles[row], 0, cols - 1);
        tiles[row][cols - 1] = this.spareTile;
        return overflow;
    }

    private Tile shiftColDown(int col) {
        Tile overflow = tiles[rows - 1][col];
        for (int r = rows - 1; r > 0; r--) {
            tiles[r][col] = tiles[r - 1][col];
        }
        tiles[0][col] = this.spareTile;
        return overflow;
    }

    private Tile shiftColUp(int col) {
        Tile overflow = tiles[0][col];
        for (int r = 0; r < rows - 1; r++) {
            tiles[r][col] = tiles[r + 1][col];
        }
        tiles[rows - 1][col] = this.spareTile;
        return overflow;
    }

    private void validateBounds(Coordinates c) {
        if (c.getX() < 0 || c.getX() >= cols || c.getY() < 0 || c.getY() >= rows) {
            throw new IndexOutOfBoundsException("Coordinate off board");
        }
    }
}