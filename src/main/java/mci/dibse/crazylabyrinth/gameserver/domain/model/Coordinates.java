package mci.dibse.crazylabyrinth.gameserver.domain.model;

import jakarta.validation.constraints.Min;

/**
 * Immutable value object representing coordinates on the game board.
 * <p>
 * This is a domain value object - it belongs in the domain layer as it represents
 * a fundamental concept in the game's domain model.
 * Matches API spec Coordinates schema.
 * </p>
 * <p>
 * Using Java record to ensure immutability and proper value semantics.
 * Jackson can deserialize this automatically without additional annotations.
 * </p>
 * @param x the x-coordinate (column)
 * @param y the y-coordinate (row)
 */
public record Coordinates(
    @Min(value = 0, message = "X coordinate must be non-negative")
    int x,

    @Min(value = 0, message = "Y coordinate must be non-negative")
    int y
) {
    /**
     * Validates coordinates are non-negative.
     */
    public Coordinates {
        if (x < 0 || y < 0) {
            throw new IllegalArgumentException("Coordinates must be non-negative");
        }
    }
}

