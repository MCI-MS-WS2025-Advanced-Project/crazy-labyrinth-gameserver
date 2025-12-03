package mci.dibse.crazylabyrinth.gameserver.domain.event;

import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;

/**
 * Domain event indicating that the game board has been shifted by a player.
 * <p>
 * This event is published whenever a player executes a tile push action that shifts
 * a row or column on the board.
 * </p>
 */
public class BoardShiftedEvent extends DomainEvent {

    /**
     * The ID of the game in which the shift occurred.
     */
    private final String gameId;

    /**
     * The ID of the player who performed the shift.
     */
    private final String playerId;

    /**
     * The row or column index that was shifted.
     */
    private final int rowOrColIndex;

    /**
     * The direction in which the shift was performed.
     */
    private final Direction direction;

    /**
     * Constructs a BoardShiftedEvent for the specified game and shift action.
     * @param gameId the ID of the game
     * @param playerId the ID of the player performing the shift
     * @param rowOrColIndex the row or column index being shifted
     * @param direction the direction of the shift
     */
    public BoardShiftedEvent(String gameId, String playerId, int rowOrColIndex, Direction direction) {
        super();
        this.gameId = gameId;
        this.playerId = playerId;
        this.rowOrColIndex = rowOrColIndex;
        this.direction = direction;
    }

    /**
     * Returns the ID of the game in which the shift occurred.
     * @return the game ID
     */
    public String getGameId() {
        return gameId;
    }

    /**
     * Returns the ID of the player who performed the shift.
     * @return the player ID
     */
    public String getPlayerId() {
        return playerId;
    }

    /**
     * Returns the row or column index that was shifted.
     * @return the shift index
     */
    public int getRowOrColIndex() {
        return rowOrColIndex;
    }

    /**
     * Returns the direction in which the shift was performed.
     * @return the shift direction
     */
    public Direction getDirection() {
        return direction;
    }
}
