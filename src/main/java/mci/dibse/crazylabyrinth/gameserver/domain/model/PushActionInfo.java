package mci.dibse.crazylabyrinth.gameserver.domain.model;

import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;

/**
 * Immutable value object representing information about a push action.
 * <p>
 * This is a domain value object - it belongs in the domain layer as it represents
 * game state information.
 * </p>
 * <p>
 * Used to track the last push action to prevent immediate reversals.
 * </p>
 * @param index the row or column index that was pushed
 * @param direction the direction of the push
 */
public record PushActionInfo(int index, Direction direction) {
    /**
     * Validates push action info.
     */
    public PushActionInfo {
        if (index < 0) {
            throw new IllegalArgumentException("Push index must be non-negative");
        }
        if (direction == null) {
            throw new IllegalArgumentException("Push direction cannot be null");
        }
    }

    /**
     * Checks if this push action is the reverse of another push action.
     * @param otherIndex the other push index
     * @param otherDir the other push direction
     * @return true if this is the reverse action
     */
    public boolean isReverseOf(int otherIndex, Direction otherDir) {
        if (this.index != otherIndex) {
            return false;
        }
        return switch (this.direction) {
            case LEFT -> otherDir == Direction.RIGHT;
            case RIGHT -> otherDir == Direction.LEFT;
            case UP -> otherDir == Direction.DOWN;
            case DOWN -> otherDir == Direction.UP;
        };
    }
}

