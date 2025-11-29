package mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.command;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.BoardSize;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.CommandType;

@Data
@EqualsAndHashCode(callSuper = true)
public class StartGameCommand extends Command {
    private BoardSize boardSize;
    private int treasureCardCount = 24;
    private int totalBonusCount = 0;
    private Integer gameDurationInSeconds;

    public StartGameCommand() {
        super(CommandType.START_GAME);
    }

    public StartGameCommand(
            BoardSize boardSize,
            int treasureCardCount,
            int totalBonusCount,
            Integer gameDurationInSeconds) {
        super(CommandType.START_GAME);
        this.boardSize = boardSize;
        this.treasureCardCount = treasureCardCount;
        this.totalBonusCount = totalBonusCount;
        this.gameDurationInSeconds = gameDurationInSeconds;
    }
}
