package mci.dibse.crazylabyrinth.gameserver.idea.application.service;

/**
 * Service interface for managing game and turn timers.
 * Provides methods to start and stop timers for the game and individual turns,
 * as well as retrieving the total turn time in seconds.
 */
public interface GameTimerService {
    /**
     * Starts the game timer for the specified duration in seconds.
     * @param durationSeconds the duration of the game timer in seconds
     */
    void startGameTimer(long durationSeconds);

    /**
     * Stops the game timer.
     */
    void stopGameTimer();

    /**
     * Starts the turn timer for the specified player.
     * @param playerId the ID of the player whose turn timer is started
     */
    void startTurnTimer(String playerId);

    /**
     * Stops the turn timer.
     */
    void stopTurnTimer();

    /**
     * Returns the total turn time in seconds.
     * @return the total turn time in seconds
     */
    Integer getTotalTurnTimeSeconds();
}