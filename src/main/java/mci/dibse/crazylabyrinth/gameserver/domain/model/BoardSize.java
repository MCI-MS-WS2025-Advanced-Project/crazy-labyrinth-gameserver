package mci.dibse.crazylabyrinth.gameserver.domain.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * Represents the size of the Crazy Labyrinth game board.
 * <p>
 * Immutable value object storing the number of rows and columns for board initialization and validation.
 * Matches API spec BoardSize: rows/cols (minimum: 3, maximum: 11, default: 7).
 * </p>
 * @param rows Number of rows in the board
 * @param cols Number of columns in the board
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
     * Constructor for Jackson deserialization with default values.
     * API spec specifies default of 7 for both rows and cols.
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
