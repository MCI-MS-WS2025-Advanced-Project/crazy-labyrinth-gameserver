package mci.dibse.crazylabyrinth.gameserver.message.event;

import java.util.List;
import java.util.Objects;
import mci.dibse.crazylabyrinth.gameserver.model.GameBoard;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerState;
import mci.dibse.crazylabyrinth.gameserver.model.enums.EventType;

public class GameStartedEvent extends Event {
    private GameBoard initialBoard;
    private List<PlayerState> players;

    public GameStartedEvent() {
        super(null);
    }

    public GameStartedEvent(GameBoard initialBoard, List<PlayerState> players) {
        super(EventType.GAME_STARTED);
        this.initialBoard = initialBoard;
        this.players = players;
    }

    public GameBoard getInitialBoard() {
        return initialBoard;
    }

    public void setInitialBoard(GameBoard initialBoard) {
        this.initialBoard = initialBoard;
    }

    public List<PlayerState> getPlayers() {
        return players;
    }

    public void setPlayers(List<PlayerState> players) {
        this.players = players;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        GameStartedEvent that = (GameStartedEvent) o;
        return Objects.equals(initialBoard, that.initialBoard) &&
               Objects.equals(players, that.players);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), initialBoard, players);
    }

    @Override
    public String toString() {
        return "GameStartedEvent{" +
               "initialBoard=" + initialBoard +
               ", players=" + players +
               ", type=" + getType() +
               '}';
    }
}

