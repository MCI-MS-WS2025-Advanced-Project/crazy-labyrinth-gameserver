package mci.dibse.crazylabyrinth.gameserver.application.dto.model;

import java.util.List;

/**
 * Data Transfer Object representing the complete game state.
 * Used as a boundary between application and infrastructure layers.
 * <p>
 * This DTO prevents infrastructure layer from depending on domain models.
 * </p>
 */
public class GameStateDTO {

    private String gameId;
    private String gameStatus;
    private GameBoardDTO board;
    private List<PlayerStateDTO> players;
    private String currentPlayerId;
    private String currentTurnState;

    public GameStateDTO() {
    }

    public GameStateDTO(String gameId, String gameStatus, GameBoardDTO board,
                        List<PlayerStateDTO> players, String currentPlayerId,
                        String currentTurnState) {
        this.gameId = gameId;
        this.gameStatus = gameStatus;
        this.board = board;
        this.players = players;
        this.currentPlayerId = currentPlayerId;
        this.currentTurnState = currentTurnState;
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

    public GameBoardDTO getBoard() {
        return board;
    }

    public void setBoard(GameBoardDTO board) {
        this.board = board;
    }

    public List<PlayerStateDTO> getPlayers() {
        return players;
    }

    public void setPlayers(List<PlayerStateDTO> players) {
        this.players = players;
    }

    public String getCurrentPlayerId() {
        return currentPlayerId;
    }

    public void setCurrentPlayerId(String currentPlayerId) {
        this.currentPlayerId = currentPlayerId;
    }

    public String getCurrentTurnState() {
        return currentTurnState;
    }

    public void setCurrentTurnState(String currentTurnState) {
        this.currentTurnState = currentTurnState;
    }
}

