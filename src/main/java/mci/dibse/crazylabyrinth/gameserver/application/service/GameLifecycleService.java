package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.event.*;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.port.TimerServicePort;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.service.AiDecisionService;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Application service responsible for coordinating infrastructure concerns related to game lifecycle.
 * Handles infrastructure orchestration in response to domain events (via DomainEventHandler):
 * - Turn advancement infrastructure (timers, AI triggering, notifications)
 * - Game completion infrastructure (timer cleanup, notifications)
 * Handles infrastructure orchestration in response to application events (via ApplicationEventHandler):
 * - Timer expiration handling
 *
 * Note: This service does NOT manage game business logic - the domain model handles that.
 * This service only coordinates infrastructure reactions to events.
 * Event listeners should be in event handler classes, not in this service.
 */
@Service
public class GameLifecycleService {

    private final GameRepositoryPort gameRepository;
    private final TimerServicePort timerService;
    private final AiDecisionService aiService;
    private final DomainEventPublisher eventPublisher;
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * Constructs a GameLifecycleService with required dependencies.
     */
    public GameLifecycleService(
            GameRepositoryPort gameRepository,
            TimerServicePort timerService,
            AiDecisionService aiService,
            DomainEventPublisher eventPublisher,
            ApplicationEventPublisher applicationEventPublisher) {
        this.gameRepository = gameRepository;
        this.timerService = timerService;
        this.aiService = aiService;
        this.eventPublisher = eventPublisher;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    /**
     * Handles infrastructure concerns after turn advancement.
     * Called by event handler in response to TurnAdvancedEvent from domain.
     * Coordinates timer, notifications, and AI triggering.
     * @param currentPlayerId the ID of the new current player
     */
    public void onTurnAdvanced(String currentPlayerId) {
        Game game = gameRepository.getGame();
        if (game == null) {
            return;
        }

        timerService.startTurnTimer(currentPlayerId);

        applicationEventPublisher.publish(
                new PlayerTurnStartedEvent(
                        game.getCurrentPlayer(),
                        game.getBoard().getSpareTile(),
                        timerService.getTotalTurnTimeSeconds()
                )
        );

        if (game.getCurrentPlayer().isAiControlled()) {
            aiService.calculateFullTurn(game);
        }
    }

    /**
     * Handles infrastructure concerns when game finishes.
     * Called by event handler in response to GameFinishedEvent from domain.
     * Stops timers and publishes game over notification.
     * @param game the finished game instance
     */
    public void onGameFinished(Game game) {
        // Stop all timers
        timerService.stopGameTimer();
        timerService.stopTurnTimer();

        //TODO create ranking
        // Publish game over notification event (includes ranking calculated at application layer)
        applicationEventPublisher.publish(
                new GameOverNotificationEvent(game.getWinner(), List.of())
        );
    }

    /**
     * Handles game timer expiration.
     * Called by ApplicationEventHandler in response to GameTimerExpiredEvent.
     * Finishes the game early and triggers game completion infrastructure.
     */
    public void onGameTimerExpired() {
        Game game = gameRepository.getGame();

        if (game == null || game.getStatus() != GameStatus.IN_PROGRESS) {
            return;
        }

        game.finishGameEarly();
        gameRepository.save(game);
        eventPublisher.publishEventsFrom(game);

        onGameFinished(game);
    }
}

