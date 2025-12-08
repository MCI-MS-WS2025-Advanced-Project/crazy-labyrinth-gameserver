package mci.dibse.crazylabyrinth.gameserver.presentation.dto.model;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * Data transfer object for the game board in the presentation layer.
 * <p>
 * Represents the complete state of the game board including all tiles, dimensions,
 * the spare tile, and information about the last push action performed.
 * Used to communicate board state to clients for visualization.
 * </p>
 * <p>
 * Uses Lombok annotations for automatic generation of getters, setters, constructors, and equals/hashCode methods.
 * </p>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class GameBoardDTO {
    /**
     * The number of rows in the board.
     */
    private int rows;

    /**
     * The number of columns in the board.
     */
    private int cols;

    /**
     * The 2D array of tiles representing the board state.
     */
    private TileDTO[][] tiles;

    /**
     * The spare tile currently available for pushing onto the board.
     */
    private TileDTO spareTile;

    /**
     * Information about the last push action performed, if any.
     */
    private PushActionInfoDTO lastPush;
}
