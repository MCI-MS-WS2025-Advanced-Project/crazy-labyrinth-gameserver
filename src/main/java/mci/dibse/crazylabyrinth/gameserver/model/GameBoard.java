package mci.dibse.crazylabyrinth.gameserver.model;

import java.util.Arrays;
import java.util.Objects;

public class GameBoard {
    private int rows;
    private int cols;
    private Tile[][] tiles;
    private PushActionInfo lastPush;

    public GameBoard() {
    }

    public GameBoard(int rows, int cols, Tile[][] tiles, PushActionInfo lastPush) {
        this.rows = rows;
        this.cols = cols;
        this.tiles = tiles;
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

    public PushActionInfo getLastPush() {
        return lastPush;
    }

    public void setLastPush(PushActionInfo lastPush) {
        this.lastPush = lastPush;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        GameBoard gameBoard = (GameBoard) o;
        return rows == gameBoard.rows &&
               cols == gameBoard.cols &&
               Arrays.deepEquals(tiles, gameBoard.tiles) &&
               Objects.equals(lastPush, gameBoard.lastPush);
    }

    @Override
    public int hashCode() {
        int result = Objects.hash(rows, cols, lastPush);
        result = 31 * result + Arrays.deepHashCode(tiles);
        return result;
    }

    @Override
    public String toString() {
        return "GameBoard{" +
               "rows=" + rows +
               ", cols=" + cols +
               ", tiles=" + Arrays.deepToString(tiles) +
               ", lastPush=" + lastPush +
               '}';
    }
}

