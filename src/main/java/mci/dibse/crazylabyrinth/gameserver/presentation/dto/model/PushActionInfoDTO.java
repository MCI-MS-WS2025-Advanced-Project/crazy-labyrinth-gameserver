package mci.dibse.crazylabyrinth.gameserver.presentation.dto.model;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
/**
 * Data transfer object for push action information in the presentation layer.
 * <p>
 * Records information about a tile push action on the board including which
 * row/column was pushed and the direction of the push.
 * Used to communicate recent moves to clients.
 * </p>
 * <p>
 * Uses Lombok annotations for automatic generation of getters, setters, constructors, and equals/hashCode methods.
 * </p>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PushActionInfoDTO {
    /**
     * The index (row or column number) of the tile row/column that was pushed.
     */
    private int rowOrColIndex;

    /**
     * The direction in which the tile row/column was pushed.
     */
    private Direction direction;
}
