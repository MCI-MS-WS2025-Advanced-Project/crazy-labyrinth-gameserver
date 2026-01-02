package mci.dibse.crazylabyrinth.gameserver.presentation.dto.event;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.PlayerInfoDTO;

import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.EventTypeDTO;

/**
 * Presentation event sent to all clients when a player's information is updated.
 * <p>
 * Sent whenever a player's information is updated during the game.
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PlayerUpdatedEventDTO extends EventDTO {
    /**
     * The player info that was updated.
     */
    private PlayerInfoDTO player;

    /**
     * Constructs a PlayerUpdateEvent for deserialization.
     */
    public PlayerUpdatedEventDTO() {
        super(EventTypeDTO.PLAYER_UPDATED);
    }

    /**
     * Constructs a PlayerUpdateEvent with updated player info.
     * @param player the updated player info
     */
    public PlayerUpdatedEventDTO(
            PlayerInfoDTO player) {
        this.player = player;
    }
}
