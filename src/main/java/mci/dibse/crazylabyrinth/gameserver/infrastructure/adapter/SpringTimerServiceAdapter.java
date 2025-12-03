package mci.dibse.crazylabyrinth.gameserver.infrastructure.adapter;

import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.GameTimerExpiredEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.TurnTimerExpiredEvent;
import mci.dibse.crazylabyrinth.gameserver.application.port.TimerServicePort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Component;
import java.util.concurrent.ScheduledFuture;
import java.time.Instant;

/**
 * Implementation of GameTimerService using Spring's TaskScheduler.
 * <p>
 * Manages game and turn timers for the Crazy Labyrinth game server.
 * Schedules tasks for turn timeouts and game duration using scheduled futures.
 * </p>
 */
@Component
public class SpringTimerServiceAdapter implements TimerServicePort {

    /** TaskScheduler for scheduling timer tasks. */
    private final TaskScheduler taskScheduler;
    /** ApplicationEventPublisher for publishing timer events. */
    private final ApplicationEventPublisher eventPublisher;

    /** Scheduled future for the game timer task. */
    private ScheduledFuture<?> gameTask;
    /** Scheduled future for the turn timer task. */
    private ScheduledFuture<?> turnTask;
    /** Stores the total turn time in seconds. */
    private final Integer turnTimeoutSeconds;

    /**
     * Constructs a SpringGameTimerService with required dependencies.
     * @param taskScheduler the TaskScheduler for scheduling tasks
     * @param eventPublisher the ApplicationEventPublisher for publishing events
     * @param turnTimeoutSeconds the total turn time in seconds from configuration
     */
    public SpringTimerServiceAdapter(
            TaskScheduler taskScheduler,
            ApplicationEventPublisher eventPublisher,
            @Value("${game.player-timeout.seconds:30}") Integer turnTimeoutSeconds) {

        this.taskScheduler = taskScheduler;
        this.eventPublisher = eventPublisher;
        this.turnTimeoutSeconds = turnTimeoutSeconds;
    }

    /**
     * Starts the game timer for the specified duration in seconds.
     * Schedules a task to end the game after the given duration.
     * @param durationSeconds the duration of the game timer in seconds
     */
    @Override
    public void startGameTimer(long durationSeconds) {
        stopGameTimer();
        gameTask = taskScheduler.schedule(
                () -> eventPublisher.publish(new GameTimerExpiredEvent()),
                Instant.now().plusSeconds(durationSeconds)
        );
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
                () -> eventPublisher.publish(new TurnTimerExpiredEvent(playerId)),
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