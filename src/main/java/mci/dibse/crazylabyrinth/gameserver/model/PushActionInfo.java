package mci.dibse.crazylabyrinth.gameserver.model;

import mci.dibse.crazylabyrinth.gameserver.model.enums.Direction;
import java.util.Objects;

public class PushActionInfo {
    private int rowOrColIndex;
    private Direction direction;

    public PushActionInfo() {
    }

    public PushActionInfo(int rowOrColIndex, Direction direction) {
        this.rowOrColIndex = rowOrColIndex;
        this.direction = direction;
    }

    public int getRowOrColIndex() {
        return rowOrColIndex;
    }

    public void setRowOrColIndex(int rowOrColIndex) {
        this.rowOrColIndex = rowOrColIndex;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PushActionInfo that = (PushActionInfo) o;
        return rowOrColIndex == that.rowOrColIndex && direction == that.direction;
    }

    @Override
    public int hashCode() {
        return Objects.hash(rowOrColIndex, direction);
    }

    @Override
    public String toString() {
        return "PushActionInfo{" +
               "rowOrColIndex=" + rowOrColIndex +
               ", direction=" + direction +
               '}';
    }
}

