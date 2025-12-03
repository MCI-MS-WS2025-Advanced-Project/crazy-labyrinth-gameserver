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
 * Spring-based adapter implementing the TimerServicePort.
 * <p>
 * Manages game and turn timers using Spring's TaskScheduler for scheduled task execution.
 * Publishes timer expiration events through the ApplicationEventPublisher to notify
 * the application layer when timeouts occur.
 * </p>
 * <p>
 * This is an infrastructure adapter - a concrete implementation of the application port,
 * handling the technical details of timer scheduling and event publishing.
 * </p>
 */
@Component
public class SpringTimerServiceAdapter implements TimerServicePort {

    /**
     * Spring TaskScheduler for scheduling delayed tasks.
     */
    private final TaskScheduler taskScheduler;

    /**
     * Application event publisher for notifying the application of timer events.
     */
    private final ApplicationEventPublisher eventPublisher;

    /**
     * The total turn timeout duration in seconds, configurable via application properties.
     */
    private final Integer turnTimeoutSeconds;

    /**
     * Scheduled future for the active game timer task.
     */
    private ScheduledFuture<?> gameTask;

    /**
     * Scheduled future for the active turn timer task.
     */
    private ScheduledFuture<?> turnTask;

    /**
     * Constructs a SpringTimerServiceAdapter with required dependencies.
     * @param taskScheduler Spring TaskScheduler for scheduling tasks
     * @param eventPublisher application event publisher for publishing timer events
     * @param turnTimeoutSeconds the turn timeout duration in seconds from configuration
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
     * Starts a game timer that will expire after the specified duration.
     * <p>
     * Stops any existing game timer before starting a new one.
     * When the timer expires, publishes a GameTimerExpiredEvent to the application layer.
     * </p>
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
     * <p>
     * Safe to call even if no timer is running.
     * </p>
     */
    @Override
    public void stopGameTimer() {
        if (gameTask != null) {
            gameTask.cancel(false);
        }
    }

    /**
     * Starts a turn timer for the specified player that will expire after the configured timeout.
     * <p>
     * Stops any existing turn timer before starting a new one.
     * When the timer expires, publishes a TurnTimerExpiredEvent with the player ID.
     * </p>
     * @param playerId the ID of the player whose turn timer is starting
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
     * <p>
     * Safe to call even if no timer is running.
     * </p>
     */
    @Override
    public void stopTurnTimer() {
        if (turnTask != null) {
            turnTask.cancel(false);
        }
    }

    /**
     * Returns the configured turn timeout duration in seconds.
     * @return the total turn time in seconds
     */
    @Override
    public Integer getTotalTurnTimeSeconds() {
        return turnTimeoutSeconds;
    }
}