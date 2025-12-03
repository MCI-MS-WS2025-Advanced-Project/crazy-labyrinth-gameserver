package mci.dibse.crazylabyrinth.gameserver.domain.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * Immutable value object representing the dimensions of a Crazy Labyrinth game board.
 * <p>
 * Specifies the number of rows and columns for board initialization and validation.
 * All board dimensions must be between 3 and 11 inclusive. The standard board size is 7x7.
 * Implemented as a Java record to ensure immutability and proper value semantics.
 * </p>
 * @param rows the number of rows in the board (minimum: 3, maximum: 11)
 * @param cols the number of columns in the board (minimum: 3, maximum: 11)
 */
public record BoardSize(
    @Min(value = 3, message = "Rows must be at least 3")
    @Max(value = 11, message = "Rows cannot exceed 11")
    int rows,

    @Min(value = 3, message = "Cols must be at least 3")
    @Max(value = 11, message = "Cols cannot exceed 11")
    int cols
) {
    /**
     * Constructs a BoardSize with default values for unspecified dimensions.
     * <p>
     * Used by Jackson for JSON deserialization. Provides a default size of 7x7
     * if rows or cols are not specified in the input.
     * </p>
     * @param rows the number of rows (default: 7 if null)
     * @param cols the number of columns (default: 7 if null)
     */
    @JsonCreator
    public BoardSize(
            @JsonProperty(value = "rows", defaultValue = "7") Integer rows,
            @JsonProperty(value = "cols", defaultValue = "7") Integer cols) {
        this(
            rows != null ? rows : 7,
            cols != null ? cols : 7
        );
    }
}
