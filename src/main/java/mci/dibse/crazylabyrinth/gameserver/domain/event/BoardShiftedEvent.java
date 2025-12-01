package mci.dibse.crazylabyrinth.gameserver.domain.event;

import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.Direction;

/**
 * Domain event fired when the board is shifted (tile pushed).
 */
public class BoardShiftedEvent extends DomainEvent {

    private final String gameId;
    private final String playerId;
    private final int rowOrColIndex;
    private final Direction direction;

    public BoardShiftedEvent(String gameId, String playerId, int rowOrColIndex, Direction direction) {
        super();
        this.gameId = gameId;
        this.playerId = playerId;
        this.rowOrColIndex = rowOrColIndex;
        this.direction = direction;
    }

    public String getGameId() {
        return gameId;
    }

    public String getPlayerId() {
        return playerId;
    }

    public int getRowOrColIndex() {
        return rowOrColIndex;
    }

    public Direction getDirection() {
        return direction;
    }
}

