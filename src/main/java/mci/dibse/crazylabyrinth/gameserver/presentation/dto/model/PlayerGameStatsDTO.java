package mci.dibse.crazylabyrinth.gameserver.presentation.dto.model;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * Data transfer object for player game statistics in the presentation layer.
 * <p>
 * Tracks statistics about a player's performance during a game including
 * steps taken, tiles pushed, and treasures collected.
 * Used for displaying game statistics and rankings.
 * </p>
 * <p>
 * Uses Lombok annotations for automatic generation of getters, setters, constructors, and equals/hashCode methods.
 * </p>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PlayerGameStatsDTO {
    /**
     * The total number of steps (moves) taken by the player.
     */
    private int stepsTaken;

    /**
     * The total number of tiles pushed by the player during the game.
     */
    private int tilesPushed;

    /**
     * The total number of treasures collected by the player.
     */
    private int treasuresCollected;
}
