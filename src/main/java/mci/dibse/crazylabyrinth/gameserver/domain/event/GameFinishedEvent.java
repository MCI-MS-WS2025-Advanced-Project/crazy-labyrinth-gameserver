package mci.dibse.crazylabyrinth.gameserver.domain.event;

/**
 * Domain event indicating that a game has finished and a winner has been determined.
 * <p>
 * This event is published when a game transitions from IN_PROGRESS status to FINISHED status.
 * The event captures the ID of the winning player.
 * </p>
 */
public class GameFinishedEvent extends DomainEvent {

    /**
     * The ID of the game that finished.
     */
    private final String gameId;

    /**
     * The ID of the player who won the game, or null if no winner.
     */
    private final String winnerId;

    /**
     * Constructs a GameFinishedEvent for the specified game and winner.
     * @param gameId the ID of the game that finished
     * @param winnerId the ID of the player who won, or null
     */
    public GameFinishedEvent(String gameId, String winnerId) {
        super();
        this.gameId = gameId;
        this.winnerId = winnerId;
    }

    /**
     * Returns the ID of the game that finished.
     * @return the game ID
     */
    public String getGameId() {
        return gameId;
    }

    /**
     * Returns the ID of the player who won the game.
     * @return the winner ID, or null if no winner
     */
    public String getWinnerId() {
        return winnerId;
    }
}
