package mci.dibse.crazylabyrinth.gameserver.application.port;

/**
 * Application port defining the contract for timer management services.
 * <p>
 * Abstracts the infrastructure concern of scheduling and managing game and turn timers.
 * Allows for different timer implementations while keeping the application layer decoupled.
 * </p>
 */
public interface TimerServicePort {

    /**
     * Starts a timer for the duration of the entire game.
     * <p>
     * When the timer expires, a GameTimerExpiredEvent will be published.
     * </p>
     * @param durationSeconds the duration of the game timer in seconds
     */
    void startGameTimer(long durationSeconds);

    /**
     * Stops the currently running game timer.
     */
    void stopGameTimer();

    /**
     * Starts a timer for a specific player's turn.
     * <p>
     * When the timer expires, a TurnTimerExpiredEvent will be published.
     * </p>
     * @param playerId the unique identifier of the player whose turn is starting
     */
    void startTurnTimer(String playerId);

    /**
     * Stops the currently running turn timer.
     */
    void stopTurnTimer();

    /**
     * Returns the configured turn timeout duration.
     * @return the total turn time in seconds
     */
    Integer getTotalTurnTimeSeconds();

    /**
     * Retrieves the end time of the game timer.
     * @return the game end time as a formatted string
     */
    String getGameEndTime();

    /**
     * Retrieves the end time of the turn timer.
     * @return the turn end time as a formatted string
     */
    String getTurnEndTime();
}