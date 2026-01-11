package mci.dibse.crazylabyrinth.gameserver.application.model;

import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.TurnState;

import java.util.List;

/**
 * Represents the complete state of the game.
 * Contains information about the game ID, status, board, players, and current turn state.
 */
public class GameState {

    private String gameId;
    private String gameStatus;
    private GameBoard board;
    private List<PlayerWithSessionState> players;
    private String currentPlayerId;
    private TurnState currentTurnState;
    private String currentTurnEndTime;
    private String gameEndTime;

    public GameState() {
    }

    public GameState(String gameId,
                     String gameStatus,
                     GameBoard board,
                     List<PlayerWithSessionState> players,
                     String currentPlayerId,
                     TurnState currentTurnState,
                     String currentTurnEndTime,
                     String gameEndTime) {
        this.gameId = gameId;
        this.gameStatus = gameStatus;
        this.board = board;
        this.players = players;
        this.currentPlayerId = currentPlayerId;
        this.currentTurnState = currentTurnState;
        this.currentTurnEndTime = currentTurnEndTime;
        this.gameEndTime = gameEndTime;
    }

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public String getGameStatus() {
        return gameStatus;
    }

    public void setGameStatus(String gameStatus) {
        this.gameStatus = gameStatus;
    }

    public GameBoard getBoard() {
        return board;
    }

    public void setBoard(GameBoard board) {
        this.board = board;
    }

    public List<PlayerWithSessionState> getPlayers() {
        return players;
    }

    public void setPlayers(List<PlayerWithSessionState> players) {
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
    public String getCurrentTurnEndTime() {
        return currentTurnEndTime;
    }
    public void setCurrentTurnEndTime(String currentTurnEndTime) {
        this.currentTurnEndTime = currentTurnEndTime;
    }
    public String getGameEndTime() {
        return gameEndTime;
    }
    public void setGameEndTime(String gameEndTime) {
        this.gameEndTime = gameEndTime;
    }
}
