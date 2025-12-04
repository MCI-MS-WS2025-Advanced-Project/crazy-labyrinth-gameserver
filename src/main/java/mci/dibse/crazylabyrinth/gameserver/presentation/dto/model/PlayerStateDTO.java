package mci.dibse.crazylabyrinth.gameserver.presentation.dto.model;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.AchievementType;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;
import java.util.ArrayList;
import java.util.List;

/**
 * Data transfer object for complete player state in the presentation layer.
 * <p>
 * Represents a player with both basic information (via PlayerInfoDTO) and their
 * current game state including position, treasures, and achievements.
 * Uses composition instead of inheritance for better design flexibility.
 * The @JsonUnwrapped annotation flattens PlayerInfo fields into the JSON output.
 * Matches the API specification PlayerState schema for JSON serialization.
 * </p>
 * <p>
 * Uses Lombok annotations for automatic generation of getters, setters, constructors, and equals/hashCode methods.
 * </p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlayerStateDTO {
    /**
     * The player's basic information (ID, name, color, admin status, ready status).
     * Flattened into parent JSON via @JsonUnwrapped.
     */
    @JsonUnwrapped
    private PlayerInfoDTO playerInfo;

    /**
     * The current board position of the player.
     */
    private CoordinatesDTO currentPosition;

    /**
     * The home position where the player started.
     */
    private CoordinatesDTO homePosition;

    /**
     * The list of treasures already found by this player.
     */
    private List<TreasureDTO> treasuresFound = new ArrayList<>();

    /**
     * The current target treasure this player is seeking.
     */
    private TreasureDTO currentTreasure;

    /**
     * The number of remaining treasures in this player's treasure deck.
     */
    private int remainingTreasureCount;

    /**
     * The achievements unlocked by this player.
     */
    private List<AchievementType> achievements = new ArrayList<>();

    /**
     * The bonuses available for this player to use.
     */
    private List<BonusType> availableBonuses = new ArrayList<>();
}
