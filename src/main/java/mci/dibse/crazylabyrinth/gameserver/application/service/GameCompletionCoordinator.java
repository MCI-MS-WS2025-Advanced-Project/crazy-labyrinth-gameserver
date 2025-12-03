package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.event.GameOverNotificationEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.mapper.ApplicationDTOMapper;
import mci.dibse.crazylabyrinth.gameserver.application.port.TimerServicePort;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Coordinates game completion infrastructure concerns.
 * <p>
 * Responsibilities:
 * - Stop timers when game finishes
 * - Publish game over notifications
 * - Handle game timer expiration
 * </p>
 * <p>
 * This service orchestrates infrastructure cleanup and notifications
 * when games end, but does NOT contain business logic.
 * </p>
 */
@Service
public class GameCompletionCoordinator {

    private final GameRepositoryPort gameRepository;
    private final TimerServicePort timerService;
    private final TurnCoordinator turnCoordinator;
    private final DomainEventPublisher domainEventPublisher;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final ApplicationDTOMapper applicationDtoMapper;

    public GameCompletionCoordinator(
            GameRepositoryPort gameRepository,
            TimerServicePort timerService,
            TurnCoordinator turnCoordinator,
            DomainEventPublisher domainEventPublisher,
            ApplicationEventPublisher applicationEventPublisher,
            ApplicationDTOMapper applicationDtoMapper) {
        this.gameRepository = gameRepository;
        this.timerService = timerService;
        this.turnCoordinator = turnCoordinator;
        this.domainEventPublisher = domainEventPublisher;
        this.applicationEventPublisher = applicationEventPublisher;
        this.applicationDtoMapper = applicationDtoMapper;
    }

    /**
     * Coordinates infrastructure when game finishes.
     * Called by DomainEventHandler in response to GameFinishedEvent.
     *
     * @param game the finished game
     */
    public void onGameFinished(Game game) {
        stopAllTimers();
        notifyGameOver(game);
    }

    /**
     * Handles game timer expiration.
     * Called by ApplicationEventHandler in response to GameTimerExpiredEvent.
     * Finishes the game early through the domain model.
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
        turnCoordinator.stopTurnTimer();
    }

    private void notifyGameOver(Game game) {
        //TODO create ranking
        var gameOverDTO = applicationDtoMapper.mapToGameOverDTO(game.getWinner(), List.of());
        applicationEventPublisher.publish(new GameOverNotificationEvent(gameOverDTO));
    }
}

