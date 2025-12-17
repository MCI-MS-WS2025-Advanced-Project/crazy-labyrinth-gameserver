package mci.dibse.crazylabyrinth.gameserver.application.event;

/**
 * Application event published when the game timer expires.
 * <p>
 * Indicates that the maximum game duration has been reached. The application layer
 * uses this event to end the game and determine a winner based on treasure collection progress.
 * </p>
 */
public class GameTimerExpiredEvent extends ApplicationEvent {

    /**
     * Constructs a GameTimerExpiredEvent with a unique ID and timestamp.
     */
    public GameTimerExpiredEvent() {
        super();
    }
}
