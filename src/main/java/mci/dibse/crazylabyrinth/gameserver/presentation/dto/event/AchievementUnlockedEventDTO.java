package mci.dibse.crazylabyrinth.gameserver.presentation.dto.event;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.AchievementType;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.EventTypeDTO;

/**
 * Presentation event sent to all clients when a player unlocks an achievement.
 * <p>
 * Contains the player ID and the type of achievement unlocked for clients to display.
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AchievementUnlockedEventDTO extends EventDTO {
    /**
     * The ID of the player who unlocked the achievement.
     */
    private String playerId;

    /**
     * The type of achievement unlocked.
     */
    private AchievementType achievement;

    /**
     * Constructs an AchievementUnlockedEvent for deserialization.
     */
    public AchievementUnlockedEventDTO() {
        super(EventTypeDTO.ACHIEVEMENT_UNLOCKED);
    }

    /**
     * Constructs an AchievementUnlockedEvent with achievement information.
     * @param playerId the ID of the player who unlocked the achievement
     * @param achievement the type of achievement unlocked
     */
    public AchievementUnlockedEventDTO(String playerId, AchievementType achievement) {
        super(EventTypeDTO.ACHIEVEMENT_UNLOCKED);
        this.playerId = playerId;
        this.achievement = achievement;
    }
}
