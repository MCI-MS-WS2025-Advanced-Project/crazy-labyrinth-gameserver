package mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event;

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.RankingEntry;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.EventType;

@Data
@EqualsAndHashCode(callSuper = true)
public class GameOverEvent extends Event {
    private String winnerId;
    private List<RankingEntry> ranking;

    public GameOverEvent() {
        super(EventType.GAME_OVER);
    }

    public GameOverEvent(String winnerId, List<RankingEntry> ranking) {
        super(EventType.GAME_OVER);
        this.winnerId = winnerId;
        this.ranking = ranking;
    }
}
