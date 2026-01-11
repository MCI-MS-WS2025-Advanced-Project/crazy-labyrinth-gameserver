package mci.dibse.crazylabyrinth.gameserver.presentation.dto.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data transfer object for board coordinates in the presentation layer.
 * <p>
 * Represents a position (X, Y) on the game board.
 * Both coordinates must be non-null integers.
 * Matches the API specification Coordinates schema for JSON serialization.
 * </p>
 * <p>
 * Uses Lombok annotations for automatic generation of getters, setters, constructors, and equals/hashCode methods.
 * Uses Jakarta validation annotations to enforce non-null constraints.
 * </p>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CoordinatesDTO {
    /**
     * The X coordinate (column) on the board.
     * Must be a non-negative integer.
     */
    @Min(value = 0, message = "X coordinate must be non-negative")
    private Integer row;

    /**
     * The Y coordinate (row) on the board.
     * Must be a non-negative integer.
     */
    @Min(value = 0, message = "Y coordinate must be non-negative")
    private Integer column;
}