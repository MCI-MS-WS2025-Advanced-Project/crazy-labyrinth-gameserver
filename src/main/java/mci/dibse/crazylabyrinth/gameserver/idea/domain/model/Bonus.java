package mci.dibse.crazylabyrinth.gameserver.idea.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.BonusType;

/**
 * Represents a bonus in the Crazy Labyrinth game.
 * <p>
 * Stores the bonus identifier and type. Used for associating bonuses with tiles and players.
 * </p>
 */
@Data
@AllArgsConstructor
public class Bonus {
    /** Unique identifier for the bonus. */
    private int id;
    /** The type of bonus (e.g., BEAM, SWAP, etc.). */
    private BonusType type;
}
