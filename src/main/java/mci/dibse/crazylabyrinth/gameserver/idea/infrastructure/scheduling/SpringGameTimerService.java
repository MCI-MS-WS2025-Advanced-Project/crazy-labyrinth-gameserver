package mci.dibse.crazylabyrinth.gameserver.idea.infrastructure.scheduling;

import mci.dibse.crazylabyrinth.gameserver.idea.application.service.GameTimerService;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;
import java.util.concurrent.ScheduledFuture;
import java.time.Instant;

@Service
public class SpringGameTimerService implements GameTimerService {

    private final TaskScheduler taskScheduler;
    private final GameplayService gameplayService; // Circular dependency handling needed usually*

    private ScheduledFuture<?> gameTask;
    private ScheduledFuture<?> turnTask;

    public SpringGameTimerService(TaskScheduler taskScheduler, GameplayService gameplayService) {
        this.taskScheduler = taskScheduler;
        this.gameplayService = gameplayService;
    }

    @Override
    public void startTurnTimer(String playerId) {
        stopTurnTimer(); // Clear existing

        turnTask = taskScheduler.schedule(
                () -> gameplayService.handleTurnTimeout(playerId),
                Instant.now().plusSeconds(30)
        );
    }

    @Override
    public void stopTurnTimer() {
        if (turnTask != null) {
            turnTask.cancel(false);
        }
    }

    @Override
    public void startTimer(int durationInSeconds) {

    }

    @Override
    public void stopTimer() {

    }

    @Override
    public Integer getRemainingTimeInSeconds() {
        return 0;
    }

    @Override
    public boolean isTimerActive() {
        return false;
    }
}