package mci.dibse.crazylabyrinth.gameserver.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class GameBoard {
    private int rows;
    private int cols;
    private Tile[][] tiles;
    private Tile spareTile;
    private PushActionInfo lastPush;

    public GameBoard() {
    }

    public GameBoard(int rows, int cols, Tile[][] tiles, Tile spareTile, PushActionInfo lastPush) {
        this.rows = rows;
        this.cols = cols;
        this.tiles = tiles;
        this.spareTile = spareTile;
        this.lastPush = lastPush;
    }

    public int getRows() {
        return rows;
    }

    public void setRows(int rows) {
        this.rows = rows;
    }

    public int getCols() {
        return cols;
    }

    public void setCols(int cols) {
        this.cols = cols;
    }

    public Tile[][] getTiles() {
        return tiles;
    }

    public void setTiles(Tile[][] tiles) {
        this.tiles = tiles;
    }

    public Tile getSpareTile() {
        return spareTile;
    }

    public void setSpareTile(Tile spareTile) {
        this.spareTile = spareTile;
    }

    public PushActionInfo getLastPush() {
        return lastPush;
    }

    public void setLastPush(PushActionInfo lastPush) {
        this.lastPush = lastPush;
    }

    /**
     * Collect all treasures from the game board tiles.
     *
     * @return list of all treasures found on the board
     */
    public List<Treasure> getAllTreasures() {
        List<Treasure> allTreasures = new ArrayList<>();
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                Tile tile = tiles[row][col];
                if (tile.getTreasure() != null) {
                    allTreasures.add(tile.getTreasure());
                }
            }
        }
        return allTreasures;
    }

    /**
     * Get the tile at the specified coordinates.
     *
     * @param coordinates the coordinates
     * @return the tile at the position
     */
    public Tile getTileAt(Coordinates coordinates) {
        return tiles[coordinates.getY()][coordinates.getX()];
    }

    /**
     * Push a row or column of tiles in the specified direction.
     * This method handles the tile array manipulation and updates player positions.
     *
     * @param rowOrColIndex the row or column index to push
     * @param direction the direction to push
     * @param tileEntrances the entrances for the spare tile
     * @param playerStates the list of player states to update positions
     * @return the result of the push operation
     */
    public PushResult pushTile(int rowOrColIndex, mci.dibse.crazylabyrinth.gameserver.model.enums.Direction direction,
                               List<mci.dibse.crazylabyrinth.gameserver.model.enums.Direction> tileEntrances,
                               List<PlayerState> playerStates) {
        // Update spare tile entrances
        spareTile.setEntrances(tileEntrances);

        Tile newSpareTile = null;

        switch (direction) {
            case RIGHT:
                newSpareTile = pushRowRight(rowOrColIndex);
                updatePlayerPositionsHorizontal(rowOrColIndex, true, playerStates);
                break;

            case LEFT:
                newSpareTile = pushRowLeft(rowOrColIndex);
                updatePlayerPositionsHorizontal(rowOrColIndex, false, playerStates);
                break;

            case DOWN:
                newSpareTile = pushColumnDown(rowOrColIndex);
                updatePlayerPositionsVertical(rowOrColIndex, true, playerStates);
                break;

            case UP:
                newSpareTile = pushColumnUp(rowOrColIndex);
                updatePlayerPositionsVertical(rowOrColIndex, false, playerStates);
                break;
        }

        spareTile = newSpareTile;
        lastPush = new PushActionInfo(rowOrColIndex, direction);

        return new PushResult(newSpareTile);
    }

    /**
     * Push a row to the right.
     */
    private Tile pushRowRight(int row) {
        Tile pushed = tiles[row][cols - 1];
        for (int col = cols - 1; col > 0; col--) {
            tiles[row][col] = tiles[row][col - 1];
        }
        tiles[row][0] = spareTile;
        return pushed;
    }

    /**
     * Push a row to the left.
     */
    private Tile pushRowLeft(int row) {
        Tile pushed = tiles[row][0];
        for (int col = 0; col < cols - 1; col++) {
            tiles[row][col] = tiles[row][col + 1];
        }
        tiles[row][cols - 1] = spareTile;
        return pushed;
    }

    /**
     * Push a column down.
     */
    private Tile pushColumnDown(int col) {
        Tile pushed = tiles[rows - 1][col];
        for (int row = rows - 1; row > 0; row--) {
            tiles[row][col] = tiles[row - 1][col];
        }
        tiles[0][col] = spareTile;
        return pushed;
    }

    /**
     * Push a column up.
     */
    private Tile pushColumnUp(int col) {
        Tile pushed = tiles[0][col];
        for (int row = 0; row < rows - 1; row++) {
            tiles[row][col] = tiles[row + 1][col];
        }
        tiles[rows - 1][col] = spareTile;
        return pushed;
    }

    /**
     * Update player positions after a horizontal push.
     */
    private void updatePlayerPositionsHorizontal(int row, boolean pushingRight, List<PlayerState> playerStates) {
        if (playerStates == null) {
            return;
        }

        for (PlayerState player : playerStates) {
            Coordinates pos = player.getCurrentPosition();
            if (pos != null && pos.getY() == row) {
                if (pushingRight) {
                    // If at the end, wrap to the beginning
                    if (pos.getX() == cols - 1) {
                        pos.setX(0);
                    } else {
                        pos.setX(pos.getX() + 1);
                    }
                } else {
                    // Pushing left
                    if (pos.getX() == 0) {
                        pos.setX(cols - 1);
                    } else {
                        pos.setX(pos.getX() - 1);
                    }
                }
            }
        }
    }

    /**
     * Update player positions after a vertical push.
     */
    private void updatePlayerPositionsVertical(int col, boolean pushingDown, List<PlayerState> playerStates) {
        if (playerStates == null) {
            return;
        }

        for (PlayerState player : playerStates) {
            Coordinates pos = player.getCurrentPosition();
            if (pos != null && pos.getX() == col) {
                if (pushingDown) {
                    // If at the bottom, wrap to the top
                    if (pos.getY() == rows - 1) {
                        pos.setY(0);
                    } else {
                        pos.setY(pos.getY() + 1);
                    }
                } else {
                    // Pushing up
                    if (pos.getY() == 0) {
                        pos.setY(rows - 1);
                    } else {
                        pos.setY(pos.getY() - 1);
                    }
                }
            }
        }
    }

    /**
     * Result of a push operation.
     */
    public record PushResult(Tile newSpareTile) {
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        GameBoard gameBoard = (GameBoard) o;
        return rows == gameBoard.rows &&
               cols == gameBoard.cols &&
               Arrays.deepEquals(tiles, gameBoard.tiles) &&
               Objects.equals(spareTile, gameBoard.spareTile) &&
               Objects.equals(lastPush, gameBoard.lastPush);
    }

    @Override
    public int hashCode() {
        int result = Objects.hash(rows, cols, spareTile, lastPush);
        result = 31 * result + Arrays.deepHashCode(tiles);
        return result;
    }

    @Override
    public String toString() {
        return "GameBoard{" +
               "rows=" + rows +
               ", cols=" + cols +
               ", tiles=" + Arrays.deepToString(tiles) +
               ", spareTile=" + spareTile +
               ", lastPush=" + lastPush +
               '}';
    }
}

