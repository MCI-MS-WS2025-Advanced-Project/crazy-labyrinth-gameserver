package mci.dibse.crazylabyrinth.gameserver.presentation.dto.model;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * Data transfer object for treasure information in the presentation layer.
 * <p>
 * Represents a treasure item on the game board or in a player's collection.
 * Used for JSON serialization in client-server communication.
 * </p>
 * <p>
 * Uses Lombok annotations for automatic generation of getters, setters, constructors, and equals/hashCode methods.
 * </p>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class TreasureDTO {
    /**
     * Unique identifier for this treasure.
     */
    private int id;

    /**
     * Display name of the treasure.
     */
    private String name;
}
