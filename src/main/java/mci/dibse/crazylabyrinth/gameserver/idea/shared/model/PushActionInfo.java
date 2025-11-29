package mci.dibse.crazylabyrinth.gameserver.idea.shared.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.Direction;

@Data
@AllArgsConstructor
public class PushActionInfo {

    private final int rowOrColIndex; // immutable is better for Value Objects
    private final Direction direction;

    /**
     * Checks if a proposed move is the exact reverse of this move.
     * In Labyrinth, you cannot push a row back immediately after it was pushed.
     */
    public boolean isReverseOf(int newIndex, Direction newDirection) {
        if (this.rowOrColIndex != newIndex) {
            return false;
        }

        return isOpposite(newDirection);
    }

    private boolean isOpposite(Direction other) {
        return switch (this.direction) {
            case UP    -> other == Direction.DOWN;
            case DOWN  -> other == Direction.UP;
            case LEFT  -> other == Direction.RIGHT;
            case RIGHT -> other == Direction.LEFT;
        };
    }
}