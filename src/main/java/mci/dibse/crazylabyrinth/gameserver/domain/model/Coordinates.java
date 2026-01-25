package mci.dibse.crazylabyrinth.gameserver.domain.model;


/**
 * Immutable value object representing a position on the Crazy Labyrinth game board.
 * <p>
 * Coordinates are used to identify specific board positions and player locations.
 * This class enforces that coordinates are always non-negative and validates them at construction.
 * Implemented as a Java record to ensure immutability and proper value semantics.
 * </p>
 * @param row the row-coordinate (row position on the board)
 * @param column the column-coordinate (column position on the board)
 */
public record Coordinates(
    int row,
    int column
) {
    /**
     * Constructs Coordinates with validation that both values are non-negative.
     * @throws IllegalArgumentException if either coordinate is negative
     */
    public Coordinates {
        if (column < 0 || row < 0) {
            throw new IllegalArgumentException("Coordinates must be non-negative");
        }
    }
}

