package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.event.GameOverNotificationEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.port.TimerServicePort;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Handles the finalization of games, including stopping timers and publishing notifications.
 */
@Service
public class GameFinalizationService {

    private final GameRepositoryPort gameRepository;
    private final TimerServicePort timerService;
    private final TurnOrchestrationService turnOrchestrationService;
    private final DomainEventPublisher domainEventPublisher;
    private final ApplicationEventPublisher applicationEventPublisher;

    public GameFinalizationService(
            GameRepositoryPort gameRepository,
            TimerServicePort timerService,
            TurnOrchestrationService turnOrchestrationService,
            DomainEventPublisher domainEventPublisher,
            ApplicationEventPublisher applicationEventPublisher) {
        this.gameRepository = gameRepository;
        this.timerService = timerService;
        this.turnOrchestrationService = turnOrchestrationService;
        this.domainEventPublisher = domainEventPublisher;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    /**
     * Finalizes the game by stopping timers and notifying clients.
     *
     * @param game the game to finalize
     */
    public void onGameFinished(Game game) {
        stopAllTimers();
        notifyGameOver(game);
    }

    /**
     * Handles the expiration of the game timer by finishing the game early.
     */
    public void onGameTimerExpired() {
        Game game = gameRepository.getGame();

        if (game == null || game.getStatus() != GameStatus.IN_PROGRESS) {
            return;
        }

        game.finishGameEarly();
        gameRepository.save(game);
        domainEventPublisher.publishEventsFrom(game);

        // Domain will emit GameFinishedEvent which will trigger onGameFinished
    }

    private void stopAllTimers() {
        timerService.stopGameTimer();
        turnOrchestrationService.stopTurnTimer();
    }

    private void notifyGameOver(Game game) {
        // TODO: Implement ranking creation logic
        String winnerId = game.getWinner() != null ? game.getWinner().getId() : null;
        applicationEventPublisher.publish(new GameOverNotificationEvent(winnerId, List.of()));
    }
}
