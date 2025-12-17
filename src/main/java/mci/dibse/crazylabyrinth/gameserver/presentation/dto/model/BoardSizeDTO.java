package mci.dibse.crazylabyrinth.gameserver.presentation.dto.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data transfer object for game board dimensions in the presentation layer.
 * <p>
 * Specifies the number of rows and columns for the game board.
 * Both dimensions must be between 3 and 11 (inclusive).
 * Default size is 7x7 if not specified.
 * Matches the API specification BoardSize schema for JSON serialization.
 * </p>
 * <p>
 * Uses Lombok annotations for automatic generation of getters, setters, constructors, and equals/hashCode methods.
 * Uses Jakarta validation annotations to enforce dimension constraints.
 * </p>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BoardSizeDTO {
    /**
     * Number of rows on the board.
     * Must not be null and must be between 3 and 11 (inclusive).
     */
    @NotNull
    @Min(value = 3, message = "Rows must be at least 3")
    @Max(value = 11, message = "Rows cannot exceed 11")
    private Integer rows = 7;

    /**
     * Number of columns on the board.
     * Must not be null and must be between 3 and 11 (inclusive).
     */
    @NotNull
    @Min(value = 3, message = "Cols must be at least 3")
    @Max(value = 11, message = "Cols cannot exceed 11")
    private Integer cols = 7;
}
