package mci.dibse.crazylabyrinth.gameserver.application.ai;

import mci.dibse.crazylabyrinth.gameserver.domain.model.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Utility component providing helper functions for board-related calculations used by the AI.
 * <p>
 * The methods in this class are pure (side-effect free) and support simulation and evaluation of
 * possible moves, such as coordinate transformations after a push, rotation of tile entrances,
 * and simple board queries (e.g., treasure/bonus lookup, valid push indices).
 * </p>
 */
@Component
public class BoardSimulationHelper {

    /**
     * Calculates the new position of a coordinate after a tile push operation.
     * <p>
     * If the coordinate lies on the pushed row/column, it is shifted by one field in the push direction.
     * If it is shifted beyond the board boundary, the coordinate wraps around to the opposite side.
     * If the coordinate is not on the affected row/column, it remains unchanged.
     * </p>
     *
     * @param currentPos the current coordinate
     * @param pushIndex the pushed row (for LEFT/RIGHT) or column (for UP/DOWN)
     * @param pushDirection the direction of the push
     * @param rows total number of rows on the board
     * @param cols total number of columns on the board
     * @return the coordinate after applying the push effect (with wrap-around)
     */
    public Coordinates calculatePositionAfterPush(
            Coordinates currentPos,
            int pushIndex,
            Direction pushDirection,
            int rows,
            int cols
    ) {
        int row = currentPos.row();
        int column = currentPos.column();

        switch (pushDirection) {
            case RIGHT:
                if (row == pushIndex) {
                    column = (column + 1) % cols;
                }
                break;
            case LEFT:
                if (row == pushIndex) {
                    column = (column - 1 + cols) % cols;
                }
                break;
            case DOWN:
                if (column == pushIndex) {
                    row = (row + 1) % rows;
                }
                break;
            case UP:
                if (column == pushIndex) {
                    row = (row - 1 + rows) % rows;
                }
                break;
        }

        return new Coordinates(row, column);
    }


    /**
     * Computes the entrances of a tile after applying clockwise rotations.
     * <p>
     * Each rotation represents a 90° clockwise turn. The resulting entrance directions are returned
     * as a list (order is not semantically relevant).
     * </p>
     *
     * @param originalEntrances the original set of entrance directions
     * @param rotations the number of 90° clockwise rotations to apply (e.g., 0..3)
     * @return a list of entrance directions after rotation
     */
    public List<Direction> calculateRotatedEntrances(Set<Direction> originalEntrances, int rotations) {
        List<Direction> entrances = new ArrayList<>(originalEntrances);

        for (int i = 0; i < rotations; i++) {
            entrances = rotateEntrancesClockwise(entrances);
        }

        return entrances;
    }


    /**
     * Rotates a list of entrance directions by 90 degrees clockwise.
     * <p>
     * Each direction in the input list is rotated individually using {@link #rotateDirectionClockwise(Direction)}.
     * The relative order of the list elements is preserved.
     * </p>
     *
     * @param entrances the list of entrance directions to rotate
     * @return a new list containing the rotated directions
     */
    private List<Direction> rotateEntrancesClockwise(List<Direction> entrances) {
        List<Direction> rotated = new ArrayList<>();
        for (Direction dir : entrances) {
            rotated.add(rotateDirectionClockwise(dir));
        }
        return rotated;
    }


    /**
     * Rotates a single direction by 90 degrees clockwise.
     *
     * @param dir the direction to rotate
     * @return the rotated direction
     */
    private Direction rotateDirectionClockwise(Direction dir) {
        return switch (dir) {
            case UP -> Direction.RIGHT;
            case RIGHT -> Direction.DOWN;
            case DOWN -> Direction.LEFT;
            case LEFT -> Direction.UP;
        };
    }


    /**
     * Searches the board for the tile containing the given treasure and returns its coordinates.
     * <p>
     * If {@code treasure} is {@code null} (e.g., all treasures collected), the method returns {@code null}.
     * If the treasure cannot be found on the board, {@code null} is returned as well.
     * </p>
     *
     * @param board the game board to scan
     * @param treasure the treasure to locate (may be {@code null})
     * @return the coordinates of the tile containing the treasure, or {@code null} if not found / no treasure
     */
    public Coordinates findTreasurePosition(Board board, Treasure treasure) {
        if (treasure == null) {
            return null; // No treasure to find
        }

        Tile[][] tiles = board.getTiles();

        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getCols(); col++) {
                Tile tile = tiles[row][col];
                if (tile.getTreasure() != null && tile.getTreasure().equals(treasure)) {
                    return new Coordinates(row, col);
                }
            }
        }

        return null;
    }


    /**
     * Collects the coordinates of all tiles that currently contain a bonus.
     *
     * @param board the game board to scan
     * @return a list of coordinates for all bonus tiles (empty if none exist)
     */
    public List<Coordinates> findBonusPositions(Board board) {
        List<Coordinates> result = new ArrayList<>();
        Tile[][] tiles = board.getTiles();

        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getCols(); col++) {
                Tile tile = tiles[row][col];
                if (tile != null && tile.getBonus() != null) {
                    result.add(new Coordinates(row, col));
                }
            }
        }
        return result;
    }


    /**
     * Computes the Manhattan distance between two coordinates.
     * <p>
     * Manhattan distance is defined as {@code |rowA - rowB| + |colA - colB|}.
     * </p>
     *
     * @param a first coordinate
     * @param b second coordinate
     * @return the Manhattan distance
     */
    public int manhattanDistance(Coordinates a, Coordinates b) {
        return Math.abs(a.row() - b.row()) + Math.abs(a.column() - b.column());
    }


    /**
     * Returns all standard valid push indices according to the game rules.
     * <p>
     * For a square board this corresponds to odd indices (1, 3, 5, ...), i.e. the movable rows/columns.
     * The upper bound is derived from the board size.
     * </p>
     *
     * @param board the game board
     * @return a list of valid push indices (typically odd indices)
     */
    public List<Integer> getValidPushIndices(Board board) {
        List<Integer> indices = new ArrayList<>();
        int size = Math.max(board.getRows(), board.getCols());

        for (int i = 1; i < size; i += 2) {
            indices.add(i);
        }

        return indices;
    }


    /**
     * Returns all valid indices for "push fixed" operations.
     * <p>
     * This method returns even indices starting at 2 up to {@code size - 2}.
     * The upper bound is derived from the board size.
     * </p>
     *
     * @param board the game board
     * @return a list of valid indices for push-fixed operations (even indices in the defined range)
     */
    public List<Integer> getValidPushFixedIndices(Board board) {
        List<Integer> indices = new ArrayList<>();
        int size = Math.max(board.getRows(), board.getCols());

        for (int i = 2; i < size - 1; i += 2) {
            indices.add(i);
        }
        return indices;
    }


    /**
     * Determines which tile would be pushed out of the board for a given push operation.
     * <p>
     * The pushed-out tile is the tile at the far end of the affected row/column opposite to the insertion side.
     * This tile becomes the next spare tile after the push is executed.
     * </p>
     *
     * @param board the game board
     * @param pushIndex the pushed row (for LEFT/RIGHT) or column (for UP/DOWN)
     * @param pushDirection the direction of the push
     * @return the tile that would be pushed out by this operation
     */
    public Tile getTilePushedOut(Board board, int pushIndex, Direction pushDirection) {
        Tile[][] tiles = board.getTiles();
        int rows = board.getRows();
        int cols = board.getCols();

        switch (pushDirection) {
            case RIGHT:
                return tiles[pushIndex][cols - 1];

            case LEFT:
                return tiles[pushIndex][0];

            case DOWN:
                return tiles[rows - 1][pushIndex];

            case UP:
                return tiles[0][pushIndex];

            default:
                return null;
        }
    }


    /**
     * Checks whether the given push would directly reverse the last push operation.
     * <p>
     * A reverse push uses the same index as the last push, but the opposite direction
     * (LEFT ↔ RIGHT, UP ↔ DOWN). Such a move is disallowed by the game rules.
     * If no last push exists, the method returns {@code false}.
     * </p>
     *
     * @param board the game board containing the last push information
     * @param pushIndex the intended push index
     * @param pushDirection the intended push direction
     * @return {@code true} if the push would reverse the last push, otherwise {@code false}
     */
    public boolean isReversePush(Board board, int pushIndex, Direction pushDirection) {
        if (board.getLastPush() == null) {
            return false; // First move in the game
        }

        int lastIndex = board.getLastPush().index();
        Direction lastDirection = board.getLastPush().direction();

        if (pushIndex != lastIndex) {
            return false;
        }

        return (pushDirection == Direction.LEFT && lastDirection == Direction.RIGHT) ||
                (pushDirection == Direction.RIGHT && lastDirection == Direction.LEFT) ||
                (pushDirection == Direction.UP && lastDirection == Direction.DOWN) ||
                (pushDirection == Direction.DOWN && lastDirection == Direction.UP);
    }

}

