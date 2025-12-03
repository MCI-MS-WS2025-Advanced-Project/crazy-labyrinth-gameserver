package mci.dibse.crazylabyrinth.gameserver.presentation.dto.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Board size configuration.
 * Matches API spec BoardSize schema.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BoardSizeDTO {
    @NotNull
    @Min(value = 3, message = "Rows must be at least 3")
    @Max(value = 11, message = "Rows cannot exceed 11")
    private Integer rows = 7;  // Default value

    @NotNull
    @Min(value = 3, message = "Cols must be at least 3")
    @Max(value = 11, message = "Cols cannot exceed 11")
    private Integer cols = 7;  // Default value
}
