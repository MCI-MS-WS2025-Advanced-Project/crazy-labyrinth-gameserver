package mci.dibse.crazylabyrinth.gameserver.model;

import java.util.Objects;

public class BoardSize {
    private int rows = 7;
    private int cols = 7;

    public BoardSize() {
    }

    public BoardSize(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BoardSize boardSize = (BoardSize) o;
        return rows == boardSize.rows && cols == boardSize.cols;
    }

    @Override
    public int hashCode() {
        return Objects.hash(rows, cols);
    }

    @Override
    public String toString() {
        return "BoardSize{" +
               "rows=" + rows +
               ", cols=" + cols +
               '}';
    }
}

