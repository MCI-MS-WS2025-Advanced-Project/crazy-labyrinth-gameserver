package mci.dibse.crazylabyrinth.gameserver.presentation.dto.event;

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.RankingEntryDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.EventType;

@Data
@EqualsAndHashCode(callSuper = true)
public class GameOverEvent extends Event {
    private String winnerId;
    private List<RankingEntryDTO> ranking;

    public GameOverEvent() {
        super(EventType.GAME_OVER);
    }

    public GameOverEvent(String winnerId, List<RankingEntryDTO> ranking) {
        super(EventType.GAME_OVER);
        this.winnerId = winnerId;
        this.ranking = ranking;
    }
}
