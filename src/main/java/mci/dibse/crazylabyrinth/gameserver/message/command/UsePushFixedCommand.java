package mci.dibse.crazylabyrinth.gameserver.message.command;

import java.util.List;
import java.util.Objects;
import mci.dibse.crazylabyrinth.gameserver.model.enums.CommandType;
import mci.dibse.crazylabyrinth.gameserver.model.enums.Direction;

public class UsePushFixedCommand extends Command {
    private int rowOrColIndex;
    private Direction direction;
    private List<Direction> tileEntrances;

    public UsePushFixedCommand() {
        super(CommandType.USE_PUSH_FIXED);
    }

    public UsePushFixedCommand(int rowOrColIndex, Direction direction,
            List<Direction> tileEntrances) {
        super(CommandType.USE_PUSH_FIXED);
        this.rowOrColIndex = rowOrColIndex;
        this.direction = direction;
        this.tileEntrances = tileEntrances;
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

    public List<Direction> getTileEntrances() {
        return tileEntrances;
    }

    public void setTileEntrances(List<Direction> tileEntrances) {
        this.tileEntrances = tileEntrances;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        UsePushFixedCommand that = (UsePushFixedCommand) o;
        return rowOrColIndex == that.rowOrColIndex &&
               direction == that.direction &&
               Objects.equals(tileEntrances, that.tileEntrances);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), rowOrColIndex, direction, tileEntrances);
    }

    @Override
    public String toString() {
        return "UsePushFixedCommand{" +
               "rowOrColIndex=" + rowOrColIndex +
               ", direction=" + direction +
               ", tileEntrances=" + tileEntrances +
               ", type=" + getType() +
               '}';
    }
}