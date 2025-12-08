package mci.dibse.crazylabyrinth.gameserver.presentation.dto.model;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * Data transfer object representing a player's ranking position after game completion.
 * <p>
 * Contains the player's rank, score, and game statistics at the end of a game.
 * Used for displaying game results and rankings to clients.
 * </p>
 * <p>
 * Uses Lombok annotations for automatic generation of getters, setters, constructors, and equals/hashCode methods.
 * </p>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class RankingEntryDTO {
    /**
     * The unique identifier of the player.
     */
    private String playerId;

    /**
     * The final ranking position (1st, 2nd, 3rd, etc.).
     */
    private int rank;

    /**
     * The total score earned by the player in this game.
     */
    private int score;

    /**
     * Detailed game statistics for this player.
     */
    private PlayerGameStatsDTO stats;
}
