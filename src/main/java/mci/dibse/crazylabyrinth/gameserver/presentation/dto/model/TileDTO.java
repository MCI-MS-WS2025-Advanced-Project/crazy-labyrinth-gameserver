package mci.dibse.crazylabyrinth.gameserver.presentation.dto.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import java.util.List;

/**
 * Data transfer object for a game board tile in the presentation layer.
 * <p>
 * Represents a tile on the game board with its shape (entrance directions),
 * optional treasure or bonus, and fixed status.
 * Note: According to API spec, a tile cannot have both treasure and bonus simultaneously.
 * Matches the API specification Tile schema for JSON serialization.
 * </p>
 * <p>
 * Uses Lombok annotations for automatic generation of getters, setters, constructors, and equals/hashCode methods.
 * </p>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class TileDTO {
    /**
     * The directions in which this tile has exits/passages.
     */
    private List<Direction> entrances;

    /**
     * The treasure on this tile, if any.
     */
    private TreasureDTO treasure;

    /**
     * The bonus on this tile, if any.
     */
    private BonusType bonus;

    /**
     * Whether this tile is fixed to the board (immovable).
     */
    @JsonProperty("isFixed")
    @Getter(onMethod_ = @JsonIgnore)
    private boolean isFixed;
}
