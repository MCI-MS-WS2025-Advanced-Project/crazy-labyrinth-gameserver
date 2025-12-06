package mci.dibse.crazylabyrinth.gameserver.presentation.dto.event;

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.RankingEntryDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.EventTypeDTO;

/**
 * Presentation event sent to all clients when the game is finished.
 * <p>
 * Contains the final game results including the winner and final rankings of all players.
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class GameOverEventDTO extends EventDTO {
    /**
     * The ID of the winning player, or null if no winner.
     */
    private String winnerId;

    /**
     * The final ranking of all players.
     */
    private List<RankingEntryDTO> ranking;

    /**
     * Constructs a GameOverEvent for deserialization.
     */
    public GameOverEventDTO() {
        super(EventTypeDTO.GAME_OVER);
    }

    /**
     * Constructs a GameOverEvent with final game results.
     * @param winnerId the ID of the winning player (or null)
     * @param ranking the final ranking of all players
     */
    public GameOverEventDTO(String winnerId, List<RankingEntryDTO> ranking) {
        super(EventTypeDTO.GAME_OVER);
        this.winnerId = winnerId;
        this.ranking = ranking;
    }
}
