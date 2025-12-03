package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.application.event.GameOverNotificationEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerTurnStartedEvent;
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
    private final AIPlayerService aiPlayerService;
    private final PlayerSessionService playerSessionService;
    private final DomainEventPublisher eventPublisher;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final ApplicationDTOMapper applicationDtoMapper;

    /**
     * Constructs a GameLifecycleService with required dependencies.
     */
    public GameLifecycleService(
            GameRepositoryPort gameRepository,
            TimerServicePort timerService,
            AIPlayerService aiPlayerService,
            PlayerSessionService playerSessionService,
            DomainEventPublisher eventPublisher,
            ApplicationEventPublisher applicationEventPublisher,
            ApplicationDTOMapper applicationDtoMapper) {
        this.gameRepository = gameRepository;
        this.timerService = timerService;
        this.aiPlayerService = aiPlayerService;
        this.playerSessionService = playerSessionService;
        this.eventPublisher = eventPublisher;
        this.applicationEventPublisher = applicationEventPublisher;
        this.applicationDtoMapper = applicationDtoMapper;
    }

    public void onGameStarted(String playerId) {
        onTurnAdvanced(playerId);
    }

    /**
     * Handles infrastructure concerns after turn advancement.
     * Called by event handler in response to TurnAdvancedEvent from domain.
     * Coordinates timer, notifications, and AI triggering.
     * Maps domain models to DTOs before emitting application event.
     * @param currentPlayerId the ID of the new current player
     */
    public void onTurnAdvanced(String currentPlayerId) {
        Game game = gameRepository.getGame();
        if (game == null) {
            return;
        }

        timerService.startTurnTimer(currentPlayerId);

        // Map domain models to DTOs before emitting application event
        var currentPlayer = game.getCurrentPlayer();
        Tile spareTile =
            applicationDtoMapper.mapToTileDTO(game.getBoard().getSpareTile());

        applicationEventPublisher.publish(
                new PlayerTurnStartedEvent(
                        currentPlayer.getId(),
                        currentPlayer.getName(),
                        spareTile,
                        timerService.getTotalTurnTimeSeconds()
                )
        );

        if (playerSessionService.isAiControlled(currentPlayer.getId())) {
            aiPlayerService.executeFullTurn(game, currentPlayer.getId());
        }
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

    /**
     * Handles infrastructure concerns when game finishes.
     * Called by event handler in response to GameFinishedEvent from domain.
     * Stops timers and publishes game over notification.
     * Maps domain models to DTOs before emitting application event.
     * @param game the finished game instance
     */
    public void onGameFinished(Game game) {
        timerService.stopGameTimer();
        timerService.stopTurnTimer();

        //TODO create ranking
        // Map domain models to DTOs before emitting application event
        var gameOverDTO = applicationDtoMapper.mapToGameOverDTO(game.getWinner(), List.of());

        applicationEventPublisher.publish(new GameOverNotificationEvent(gameOverDTO)
        );
    }
}

