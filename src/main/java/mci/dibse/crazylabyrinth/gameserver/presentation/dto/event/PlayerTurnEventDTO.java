package mci.dibse.crazylabyrinth.gameserver.presentation.dto.event;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.TileDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.EventTypeDTO;

/**
 * Presentation event sent to all clients when a player's turn starts.
 * <p>
 * Contains information about the current player, the extra tile available,
 * and the turn time limit to allow clients to display turn information.
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PlayerTurnEventDTO extends EventDTO {
    /**
     * The ID of the player whose turn is starting.
     */
    private String playerId;

    /**
     * The extra/spare tile available for this turn.
     */
    private TileDTO extraTile;

    /**
     * The time limit for this turn in seconds.
     */
    private Integer turnTimeLimitSeconds;

    /**
     * Constructs a PlayerTurnEvent for deserialization.
     */
    public PlayerTurnEventDTO() {
        super(EventTypeDTO.PLAYER_TURN);
    }

    /**
     * Constructs a PlayerTurnEvent with turn information.
     * @param playerId the ID of the current player
     * @param extraTile the extra tile available for this turn
     * @param turnTimeLimitSeconds the time limit for this turn
     */
    public PlayerTurnEventDTO(String playerId, TileDTO extraTile, Integer turnTimeLimitSeconds) {
        super(EventTypeDTO.PLAYER_TURN);
        this.playerId = playerId;
        this.extraTile = extraTile;
        this.turnTimeLimitSeconds = turnTimeLimitSeconds;
    }
}
