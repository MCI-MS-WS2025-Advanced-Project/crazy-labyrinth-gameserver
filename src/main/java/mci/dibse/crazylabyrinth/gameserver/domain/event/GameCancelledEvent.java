package mci.dibse.crazylabyrinth.gameserver.domain.event;

/**
 * Domain event indicating that a game has been cancelled before completion.
 * <p>
 * This event is published when a game in progress is terminated due to specific conditions
 * such as insufficient active players or administrative action.
 * </p>
 */
public class GameCancelledEvent extends DomainEvent {

    /**
     * The ID of the game that was cancelled.
     */
    private final String gameId;

    /**
     * The reason why the game was cancelled.
     */
    private final String reason;

    /**
     * Constructs a GameCancelledEvent for the specified game and cancellation reason.
     * @param gameId the ID of the game that was cancelled
     * @param reason the reason for cancellation
     */
    public GameCancelledEvent(String gameId, String reason) {
        super();
        this.gameId = gameId;
        this.reason = reason;
    }

    /**
     * Returns the ID of the game that was cancelled.
     * @return the game ID
     */
    public String getGameId() {
        return gameId;
    }

    /**
     * Returns the reason why the game was cancelled.
     * @return the cancellation reason
     */
    public String getReason() {
        return reason;
    }
}
