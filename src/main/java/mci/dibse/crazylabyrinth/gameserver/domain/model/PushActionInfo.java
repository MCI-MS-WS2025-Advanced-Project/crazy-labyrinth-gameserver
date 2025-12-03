package mci.dibse.crazylabyrinth.gameserver.domain.model;

import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;

/**
 * Immutable value object representing information about a board push action.
 * <p>
 * Tracks the row or column index and direction of a tile push operation.
 * Used by the Board entity to prevent immediate move reversals, enforcing the rule
 * that a player cannot push the same row/column back in the opposite direction immediately
 * after another player's push.
 * This is implemented as a Java record to ensure immutability and proper value semantics.
 * </p>
 * @param index the row or column index that was pushed (0-based)
 * @param direction the direction of the push (LEFT, RIGHT, UP, or DOWN)
 */
public record PushActionInfo(int index, Direction direction) {
    /**
     * Constructs a PushActionInfo with validation of its properties.
     * <p>
     * Ensures the index is non-negative and the direction is not null.
     * </p>
     * @throws IllegalArgumentException if index is negative or direction is null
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
     * Determines if this push action is the reverse of another push action.
     * <p>
     * A push is considered a reversal if it affects the same index and moves in
     * the opposite direction (e.g., LEFT vs RIGHT, UP vs DOWN).
     * </p>
     * @param otherIndex the row or column index of the potential reverse action
     * @param otherDir the direction of the potential reverse action
     * @return true if the other action would reverse this push, false otherwise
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

