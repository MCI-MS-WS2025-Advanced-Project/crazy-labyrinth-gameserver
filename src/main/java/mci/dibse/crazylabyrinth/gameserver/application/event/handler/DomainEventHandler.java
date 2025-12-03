package mci.dibse.crazylabyrinth.gameserver.application.event.handler;

import mci.dibse.crazylabyrinth.gameserver.application.mapper.DTOMapper;
import mci.dibse.crazylabyrinth.gameserver.application.port.NotificationServicePort;
import mci.dibse.crazylabyrinth.gameserver.domain.event.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Handles domain events and triggers appropriate notifications.
 * Provides event-driven communication for domain state changes.
 */
@Component
public class DomainEventHandler {

    private static final Logger log = LoggerFactory.getLogger(DomainEventHandler.class);

    private final NotificationServicePort notificationService;
    private final GameRepositoryPort gameRepository;
    private final DTOMapper dtoMapper;
    private final mci.dibse.crazylabyrinth.gameserver.application.service.GameLifecycleService gameLifecycleService;

    public DomainEventHandler(
            NotificationServicePort notificationService,
            GameRepositoryPort gameRepository,
            DTOMapper dtoMapper,
            mci.dibse.crazylabyrinth.gameserver.application.service.GameLifecycleService gameLifecycleService) {
        this.notificationService = notificationService;
        this.gameRepository = gameRepository;
        this.dtoMapper = dtoMapper;
        this.gameLifecycleService = gameLifecycleService;
    }

    /**
     * Handles GameStartedEvent by notifying clients that the game has started.
     * @param event the game started event
     */
    @EventListener
    public void handleGameStarted(mci.dibse.crazylabyrinth.gameserver.domain.event.GameStartedEvent event) {
        Game game = gameRepository.getGame();
        if (game != null && game.getId().equals(event.getGameId())) {
            notificationService.notifyGameStarted(dtoMapper.mapToGameStateDTO(game));
        }
    }

    /**
     * Handles GameStateChangedEvent which signals completion of a player action.
     * This consolidates multiple fine-grained domain events into a single notification,
     * preventing multiple WebSocket messages per action and providing a clear synchronization point.
     * @param event the game state changed event
     */
    @EventListener
    public void handleGameStateChanged(GameStateChangedEvent event) {
        Game game = gameRepository.getGame();
        if (game != null && game.getId().equals(event.getGameId())) {
            notificationService.notifyGameStateUpdate(dtoMapper.mapToGameStateDTO(game));
        }
    }

    /**
     * Handles NextTreasureAssignedEvent by sending a player their next treasure target.
     * This is a domain event because treasure assignment is an automatic consequence
     * of collecting a treasure - part of the core game rules.
     * @param event the next treasure assigned event
     */
    @EventListener
    public void handleNextTreasureAssigned(NextTreasureAssignedEvent event) {
        notificationService.sendNextTreasure(event.getPlayerId(), event.getNextTreasure());
    }

    /**
     * Handles TurnAdvancedEvent by coordinating infrastructure concerns.
     * This is where domain event triggers application-layer orchestration:
     * - Starts turn timer (infrastructure)
     * - Publishes enriched application event with timer info
     * - Triggers AI if needed (infrastructure)
     * Domain decided turn should advance; application layer handles the "how".
     * @param event the turn advanced event
     */
    @EventListener
    public void handleTurnAdvanced(TurnAdvancedEvent event) {
        log.debug("Turn advanced from {} to {}", event.getPreviousPlayerId(), event.getCurrentPlayerId());
        gameLifecycleService.onTurnAdvanced(event.getCurrentPlayerId());
    }

    /**
     * Handles GameFinishedEvent by coordinating infrastructure cleanup and notifications.
     * Stops timers and publishes game over notification.
     * Domain decided game is finished; application layer handles cleanup.
     * @param event the game finished event
     */
    @EventListener
    public void handleGameFinished(GameFinishedEvent event) {
        Game game = gameRepository.getGame();
        if (game != null && game.getId().equals(event.getGameId())) {
            log.debug("Game finished, winner: {}", event.getWinnerId());
            gameLifecycleService.onGameFinished(game);
        }
    }
}

