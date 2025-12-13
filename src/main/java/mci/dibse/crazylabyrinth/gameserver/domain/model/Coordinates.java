package mci.dibse.crazylabyrinth.gameserver.domain.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;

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
    @Min(value = 0, message = "Y coordinate must be non-negative")
    @JsonProperty("y")
    int row,

    @Min(value = 0, message = "X coordinate must be non-negative")
    @JsonProperty("x")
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

