package mci.dibse.crazylabyrinth.gameserver.message.event;

import java.util.List;
import java.util.Objects;
import mci.dibse.crazylabyrinth.gameserver.model.GameBoard;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerState;
import mci.dibse.crazylabyrinth.gameserver.model.enums.EventType;
import mci.dibse.crazylabyrinth.gameserver.model.enums.TurnState;

public class GameStateUpdateEvent extends Event {
    private GameBoard board;
    private List<PlayerState> players;
    private String currentPlayerId;
    private TurnState currentTurnState;

    public GameStateUpdateEvent() {
        super(null);
    }

    public GameStateUpdateEvent(GameBoard board, List<PlayerState> players, String currentPlayerId,
            TurnState currentTurnState) {
        super(EventType.GAME_STATE_UPDATE);
        this.board = board;
        this.players = players;
        this.currentPlayerId = currentPlayerId;
        this.currentTurnState = currentTurnState;
    }

    public GameBoard getBoard() {
        return board;
    }

    public void setBoard(GameBoard board) {
        this.board = board;
    }

    public List<PlayerState> getPlayers() {
        return players;
    }

    public void setPlayers(List<PlayerState> players) {
        this.players = players;
    }

    public String getCurrentPlayerId() {
        return currentPlayerId;
    }

    public void setCurrentPlayerId(String currentPlayerId) {
        this.currentPlayerId = currentPlayerId;
    }

    public TurnState getCurrentTurnState() {
        return currentTurnState;
    }

    public void setCurrentTurnState(TurnState currentTurnState) {
        this.currentTurnState = currentTurnState;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        GameStateUpdateEvent that = (GameStateUpdateEvent) o;
        return Objects.equals(board, that.board) &&
               Objects.equals(players, that.players) &&
               Objects.equals(currentPlayerId, that.currentPlayerId) &&
               currentTurnState == that.currentTurnState;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), board, players, currentPlayerId, currentTurnState);
    }

    @Override
    public String toString() {
        return "GameStateUpdateEvent{" +
               "board=" + board +
               ", players=" + players +
               ", currentPlayerId='" + currentPlayerId + '\'' +
               ", currentTurnState=" + currentTurnState +
               ", type=" + getType() +
               '}';
    }
}

