package mci.dibse.crazylabyrinth.gameserver.presentation.dto.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.TurnState;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CurrentTurnInfoDTO {
    /**
     * The ID of the player whose turn it currently is.
     */
    private String currentPlayerId;
    /**
     * The time when the current turn is set to end.
     */
    private String turnEndTime;
    /**
     * The current state of the turn.
     */
    private TurnState state;
}
