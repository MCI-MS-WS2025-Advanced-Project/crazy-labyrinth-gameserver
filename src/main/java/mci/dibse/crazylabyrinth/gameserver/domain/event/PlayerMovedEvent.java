package mci.dibse.crazylabyrinth.gameserver.domain.event;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;

/**
 * Domain event indicating that a player has moved their pawn to a new board position.
 * <p>
 * This event is published whenever a player moves to a new location on the board,
 * including moves via standard movement, beam bonus, or swap bonus.
 * </p>
 */
public class PlayerMovedEvent extends DomainEvent {

    /**
     * The ID of the game in which the movement occurred.
     */
    private final String gameId;

    /**
     * The ID of the player who moved.
     */
    private final String playerId;

    /**
     * The coordinates where the player started (before the move).
     */
    private final Coordinates from;

    /**
     * The coordinates where the player ended up (after the move).
     */
    private final Coordinates to;

    /**
     * Constructs a PlayerMovedEvent for the specified movement action.
     * @param gameId the ID of the game
     * @param playerId the ID of the player who moved
     * @param from the starting position
     * @param to the ending position
     */
    public PlayerMovedEvent(String gameId, String playerId, Coordinates from, Coordinates to) {
        super();
        this.gameId = gameId;
        this.playerId = playerId;
        this.from = from;
        this.to = to;
    }

    /**
     * Returns the ID of the game in which the movement occurred.
     * @return the game ID
     */
    public String getGameId() {
        return gameId;
    }

    /**
     * Returns the ID of the player who moved.
     * @return the player ID
     */
    public String getPlayerId() {
        return playerId;
    }

    /**
     * Returns the coordinates where the player started.
     * @return the starting position
     */
    public Coordinates getFrom() {
        return from;
    }

    /**
     * Returns the coordinates where the player ended up.
     * @return the ending position
     */
    public Coordinates getTo() {
        return to;
    }
}
