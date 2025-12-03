package mci.dibse.crazylabyrinth.gameserver.domain.model;

import jakarta.validation.constraints.Min;

/**
 * Immutable value object representing a position on the Crazy Labyrinth game board.
 * <p>
 * Coordinates are used to identify specific board positions and player locations.
 * This class enforces that coordinates are always non-negative and validates them at construction.
 * Implemented as a Java record to ensure immutability and proper value semantics.
 * </p>
 * @param x the x-coordinate (column position on the board)
 * @param y the y-coordinate (row position on the board)
 */
public record Coordinates(
    @Min(value = 0, message = "X coordinate must be non-negative")
    int x,

    @Min(value = 0, message = "Y coordinate must be non-negative")
    int y
) {
    /**
     * Constructs Coordinates with validation that both values are non-negative.
     * @throws IllegalArgumentException if either coordinate is negative
     */
    public Coordinates {
        if (x < 0 || y < 0) {
            throw new IllegalArgumentException("Coordinates must be non-negative");
        }
    }
}

