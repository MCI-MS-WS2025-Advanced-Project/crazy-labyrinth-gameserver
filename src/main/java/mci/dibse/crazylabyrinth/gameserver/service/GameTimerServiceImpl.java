package mci.dibse.crazylabyrinth.gameserver.service;

import jakarta.annotation.PreDestroy;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Implementation of GameTimerService managing the game timer.
 */
@Service
public class GameTimerServiceImpl implements GameTimerService {

    private static final Logger log = LoggerFactory.getLogger(GameTimerServiceImpl.class);

    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    private ScheduledFuture<?> timerTask;
    private Instant startTime;
    private int durationInSeconds;
    private Runnable onTimeExpiredCallback;

    /**
     * Set the callback to be executed when the timer expires.
     *
     * @param callback the callback to execute
     */
    public void setOnTimeExpiredCallback(Runnable callback) {
        this.onTimeExpiredCallback = callback;
    }

    @Override
    public void startTimer(int durationInSeconds) {
        log.info("Starting game timer with duration: {} seconds", durationInSeconds);

        stopTimer();

        this.durationInSeconds = durationInSeconds;
        this.startTime = Instant.now();

        timerTask =
                scheduler.schedule(
                        () -> {
                            log.info("Game timer expired after {} seconds", durationInSeconds);
                            if (onTimeExpiredCallback != null) {
                                try {
                                    onTimeExpiredCallback.run();
                                } catch (Exception e) {
                                    log.error("Error executing timer expiration callback", e);
                                }
                            }
                        },
                        durationInSeconds,
                        TimeUnit.SECONDS);

        log.info("Game timer started successfully");
    }

    @Override
    public void stopTimer() {
        if (timerTask != null && !timerTask.isDone()) {
            log.info("Stopping game timer");
            timerTask.cancel(false);
            timerTask = null;
        }
        startTime = null;
    }

    @Override
    public Integer getRemainingTimeInSeconds() {
        if (!isTimerActive()) {
            return null;
        }

        long elapsedSeconds = Duration.between(startTime, Instant.now()).getSeconds();
        long remainingSeconds = durationInSeconds - elapsedSeconds;

        return (int) Math.max(0, remainingSeconds);
    }

    @Override
    public boolean isTimerActive() {
        return timerTask != null && !timerTask.isDone() && startTime != null;
    }

    /**
     * Shutdown the scheduler when the service is destroyed.
     */
    @PreDestroy
    public void shutdown() {
        log.info("Shutting down game timer service");
        stopTimer();
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
