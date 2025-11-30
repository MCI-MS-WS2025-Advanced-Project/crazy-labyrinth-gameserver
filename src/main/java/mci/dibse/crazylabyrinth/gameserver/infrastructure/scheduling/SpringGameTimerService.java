package mci.dibse.crazylabyrinth.gameserver.infrastructure.scheduling;

import mci.dibse.crazylabyrinth.gameserver.application.service.GameTimerService;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameplayService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;
import java.util.concurrent.ScheduledFuture;
import java.time.Instant;

/**
 * Implementation of GameTimerService using Spring's TaskScheduler.
 * <p>
 * Manages game and turn timers for the Crazy Labyrinth game server.
 * Schedules tasks for turn timeouts and game duration using scheduled futures.
 * </p>
 */
@Service
public class SpringGameTimerService implements GameTimerService {

    /** TaskScheduler for scheduling timer tasks. */
    private final TaskScheduler taskScheduler;
    /** Reference to GameplayService for handling turn timeouts. */
    private final GameplayService gameplayService;

    /** Scheduled future for the game timer task. */
    private ScheduledFuture<?> gameTask;
    /** Scheduled future for the turn timer task. */
    private ScheduledFuture<?> turnTask;
    /** Stores the total turn time in seconds. */
    private final Integer turnTimeoutSeconds;

    /**
     * Constructs a SpringGameTimerService with required dependencies.
     * @param taskScheduler the TaskScheduler for scheduling tasks
     * @param gameplayService the GameplayService for handling turn timeouts
     * @param turnTimeoutSeconds the total turn time in seconds from configuration
     */
    public SpringGameTimerService(
            TaskScheduler taskScheduler,
            GameplayService gameplayService,
            @Value("${game.player-timeout.seconds:30}") Integer turnTimeoutSeconds) {

        this.taskScheduler = taskScheduler;
        this.gameplayService = gameplayService;
        this.turnTimeoutSeconds = turnTimeoutSeconds;
    }

    /**
     * Starts the game timer for the specified duration in seconds.
     * @param durationSeconds the duration of the game timer in seconds
     */
    @Override
    public void startGameTimer(long durationSeconds) {
        // TODO: Implement game timer logic
        // Example: schedule game end event after durationSeconds
    }

    /**
     * Stops the currently running game timer, if any.
     */
    @Override
    public void stopGameTimer() {
        if (gameTask != null) {
            gameTask.cancel(false);
        }
    }

    /**
     * Starts the turn timer for the specified player, scheduling a timeout task.
     * @param playerId the ID of the player whose turn timer is started
     */
    @Override
    public void startTurnTimer(String playerId) {
        stopTurnTimer();
        turnTask = taskScheduler.schedule(
                () -> gameplayService.handlePlayerTurnTimeout(playerId),
                Instant.now().plusSeconds(turnTimeoutSeconds)
        );
    }

    /**
     * Stops the currently running turn timer, if any.
     */
    @Override
    public void stopTurnTimer() {
        if (turnTask != null) {
            turnTask.cancel(false);
        }
    }

    /**
     * Returns the total turn time in seconds.
     * @return the total turn time in seconds
     */
    @Override
    public Integer getTotalTurnTimeSeconds() {
        return turnTimeoutSeconds;
    }
}