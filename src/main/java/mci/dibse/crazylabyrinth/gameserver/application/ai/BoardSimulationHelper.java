package mci.dibse.crazylabyrinth.gameserver.application.ai;

import mci.dibse.crazylabyrinth.gameserver.domain.model.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Helper class for board simulation and geometry calculations.
 * Contains pure functions for coordinate transformations, rotations, and board state analysis.
 */
@Component
public class BoardSimulationHelper {

    /**
     * Calculates the new position of a player after a tile push operation.
     *
     * @param currentPos the current position of the player
     * @param pushIndex the index where the push occurs (row or column)
     * @param pushDirection the direction of the push
     * @param rows total number of rows on the board
     * @param cols total number of columns on the board
     * @return the new position after the push, potentially wrapped around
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
     * Calculates the rotated entrances of a tile after applying a number of clockwise rotations.
     *
     * @param originalEntrances the original set of entrances
     * @param rotations the number of 90-degree clockwise rotations to apply
     * @return list of rotated entrances
     */
    public List<Direction> calculateRotatedEntrances(Set<Direction> originalEntrances, int rotations) {
        List<Direction> entrances = new ArrayList<>(originalEntrances);

        for (int i = 0; i < rotations; i++) {
            entrances = rotateEntrancesClockwise(entrances);
        }

        return entrances;
    }

    /**
     * Rotates a list of entrances by 90 degrees clockwise.
     *
     * @param entrances the list of entrances to rotate
     * @return the rotated list of entrances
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
     * Finds the position of a specific treasure on the board.
     *
     * @param board the game board
     * @param treasure the treasure to find (can be null if all treasures collected)
     * @return the coordinates of the treasure, or null if not found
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
     * Finds the position of Bonus on the board.
     *
     * @param board the game board
     * @return the coordinates of the treasure, or null if not found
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

    //OLD TODO: DELETE when not used anymore
    /**
     * Gets the neighboring coordinate in a given direction, if valid.
     *
     * @param pos the current position
     * @param dir the direction to move
     * @param board the game board
     * @return the neighboring coordinate, or null if out of bounds
     */
    /*
    public Coordinates getNeighbor(Coordinates pos, Direction dir, Board board) {
        int row = pos.row();
        int col = pos.column();

        switch (dir) {
            case UP: row--; break;
            case DOWN: row++; break;
            case LEFT: col--; break;
            case RIGHT: col++; break;
        }

        if (col < 0 || col >= board.getCols() || row < 0 || row >= board.getRows()) {
            return null;
        }

        return new Coordinates(row, col);
    }*/

    /**
     * Calculates the Euclidean distance between two coordinates.
     *
     * @param a first coordinate
     * @param b second coordinate
     * @return the Euclidean distance
     */
    public double calculateDistance(Coordinates a, Coordinates b) {
        int dx = a.column() - b.column();
        int dy = a.row() - b.row();
        return Math.sqrt(dx * dx + dy * dy);
    }
    // TODO: Falsch?
    /*
    public double calculateDistance(Coordinates a, Coordinates b) {
        int dx = a.column() - b.row();
        int dy = a.row() - b.column();
        return Math.sqrt(dx * dx + dy * dy);
    }*/

    /**
     * Returns all valid push indices for the board (odd indices: 1, 3, 5, ...).
     *
     * @param board the game board
     * @return list of valid push indices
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
     * Calculates which tile will be pushed out when a push is executed.
     * This tile becomes the new spare tile that the opponent can use.
     *
     * @param board the game board
     * @param pushIndex the index where the push occurs (row or column number)
     * @param pushDirection the direction of the push
     * @return the tile that will be pushed out (becomes new spare tile)
     */
    public Tile getTilePushedOut(Board board, int pushIndex, Direction pushDirection) {
        Tile[][] tiles = board.getTiles();
        int rows = board.getRows();
        int cols = board.getCols();

        // tiles[row][col] convention
        switch (pushDirection) {
            case RIGHT:
                // Push from left to right at row=pushIndex
                // Rightmost tile in that row gets pushed out
                return tiles[pushIndex][cols - 1];

            case LEFT:
                // Push from right to left at row=pushIndex
                // Leftmost tile in that row gets pushed out
                return tiles[pushIndex][0];

            case DOWN:
                // Push from top to bottom at col=pushIndex
                // Bottom tile in that column gets pushed out
                return tiles[rows - 1][pushIndex];

            case UP:
                // Push from bottom to top at col=pushIndex
                // Top tile in that column gets pushed out
                return tiles[0][pushIndex];

            default:
                return null;
        }
    }

    /**
     * Checks if a push would reverse the last push operation.
     * A reverse push is not allowed in Crazy Labyrinth rules.
     *
     * @param board the game board
     * @param pushIndex the index to push at
     * @param pushDirection the direction to push
     * @return true if this push would reverse the last push, false otherwise
     */
    public boolean isReversePush(Board board, int pushIndex, Direction pushDirection) {
        if (board.getLastPush() == null) {
            return false; // First move in the game
        }

        int lastIndex = board.getLastPush().index();
        Direction lastDirection = board.getLastPush().direction();

        // Same index AND opposite direction?
        if (pushIndex != lastIndex) {
            return false;
        }

        // Check for opposite directions
        return (pushDirection == Direction.LEFT && lastDirection == Direction.RIGHT) ||
                (pushDirection == Direction.RIGHT && lastDirection == Direction.LEFT) ||
                (pushDirection == Direction.UP && lastDirection == Direction.DOWN) ||
                (pushDirection == Direction.DOWN && lastDirection == Direction.UP);
    }


}

