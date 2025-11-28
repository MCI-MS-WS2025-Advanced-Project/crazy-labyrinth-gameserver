package mci.dibse.crazylabyrinth.gameserver.service;

/**
 * Service for managing the game timer and triggering game end when time expires.
 */
public interface GameTimerService {

    /**
     * Start the game timer with the specified duration.
     *
     * @param durationInSeconds the duration of the game in seconds
     */
    void startTimer(int durationInSeconds);

    /**
     * Stop the game timer.
     */
    void stopTimer();

    /**
     * Get the remaining time in seconds.
     *
     * @return the remaining time in seconds, or null if no timer is active
     */
    Integer getRemainingTimeInSeconds();

    /**
     * Check if a timer is currently active.
     *
     * @return true if a timer is active, false otherwise
     */
    boolean isTimerActive();
}

