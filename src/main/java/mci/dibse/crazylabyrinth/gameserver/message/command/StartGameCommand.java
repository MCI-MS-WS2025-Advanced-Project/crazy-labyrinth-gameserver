package mci.dibse.crazylabyrinth.gameserver.message.command;

import mci.dibse.crazylabyrinth.gameserver.model.BoardSize;
import mci.dibse.crazylabyrinth.gameserver.model.enums.CommandType;
import java.util.Objects;

public class StartGameCommand extends Command {
    private BoardSize boardSize;
    private int treasureCardCount = 24;
    private int totalBonusCount = 0;
    private Integer gameDurationInSeconds;

    public StartGameCommand() {
        super(CommandType.START_GAME);
    }

    public StartGameCommand(BoardSize boardSize, int treasureCardCount, int totalBonusCount,
            Integer gameDurationInSeconds) {
        super(CommandType.START_GAME);
        this.boardSize = boardSize;
        this.treasureCardCount = treasureCardCount;
        this.totalBonusCount = totalBonusCount;
        this.gameDurationInSeconds = gameDurationInSeconds;
    }

    public BoardSize getBoardSize() {
        return boardSize;
    }

    public void setBoardSize(BoardSize boardSize) {
        this.boardSize = boardSize;
    }

    public int getTreasureCardCount() {
        return treasureCardCount;
    }

    public void setTreasureCardCount(int treasureCardCount) {
        this.treasureCardCount = treasureCardCount;
    }

    public int getTotalBonusCount() {
        return totalBonusCount;
    }

    public void setTotalBonusCount(int totalBonusCount) {
        this.totalBonusCount = totalBonusCount;
    }

    public Integer getGameDurationInSeconds() {
        return gameDurationInSeconds;
    }

    public void setGameDurationInSeconds(Integer gameDurationInSeconds) {
        this.gameDurationInSeconds = gameDurationInSeconds;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        StartGameCommand that = (StartGameCommand) o;
        return treasureCardCount == that.treasureCardCount &&
               totalBonusCount == that.totalBonusCount &&
               Objects.equals(boardSize, that.boardSize) &&
               Objects.equals(gameDurationInSeconds, that.gameDurationInSeconds);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), boardSize, treasureCardCount, totalBonusCount, gameDurationInSeconds);
    }

    @Override
    public String toString() {
        return "StartGameCommand{" +
               "boardSize=" + boardSize +
               ", treasureCardCount=" + treasureCardCount +
               ", totalBonusCount=" + totalBonusCount +
               ", gameDurationInSeconds=" + gameDurationInSeconds +
               ", type=" + getType() +
               '}';
    }
}

