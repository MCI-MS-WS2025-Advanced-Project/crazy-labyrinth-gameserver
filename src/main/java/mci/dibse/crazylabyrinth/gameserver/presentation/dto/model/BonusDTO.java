package mci.dibse.crazylabyrinth.gameserver.presentation.dto.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;

/**
 * Data transfer object for bonus items in the presentation layer.
 * <p>
 * Represents a special bonus item that can appear on board tiles.
 * Bonuses provide temporary gameplay advantages when collected by players.
 * Matches the API specification Bonus schema for JSON serialization.
 * </p>
 * <p>
 * Uses Lombok annotations for automatic generation of getters, setters, constructors, and equals/hashCode methods.
 * </p>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BonusDTO {
    /**
     * Unique identifier for this bonus instance.
     */
    private Integer id;

    /**
     * The type of bonus (e.g., BEAM, SWAP, PUSH_FIXED, PUSH_TWICE).
     */
    private BonusType type;
}

