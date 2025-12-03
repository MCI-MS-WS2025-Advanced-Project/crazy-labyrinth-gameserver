package mci.dibse.crazylabyrinth.gameserver.application.event.handler;

import mci.dibse.crazylabyrinth.gameserver.application.mapper.ApplicationDTOMapper;
import mci.dibse.crazylabyrinth.gameserver.application.port.NotificationServicePort;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameFinalizationService;
import mci.dibse.crazylabyrinth.gameserver.application.service.TurnOrchestrationService;
import mci.dibse.crazylabyrinth.gameserver.domain.event.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Handles domain events and coordinates appropriate infrastructure responses.
 * Delegates to specialized coordinators for turn and game completion concerns.
 */
@Component
public class DomainEventHandler {

    private static final Logger log = LoggerFactory.getLogger(DomainEventHandler.class);

    private final NotificationServicePort notificationService;
    private final GameRepositoryPort gameRepository;
    private final ApplicationDTOMapper applicationDtoMapper;
    private final TurnOrchestrationService turnOrchestrationService;
    private final GameFinalizationService gameFinalizationService;

    public DomainEventHandler(
            NotificationServicePort notificationService,
            GameRepositoryPort gameRepository,
            ApplicationDTOMapper applicationDtoMapper,
            TurnOrchestrationService turnOrchestrationService,
            GameFinalizationService gameFinalizationService) {
        this.notificationService = notificationService;
        this.gameRepository = gameRepository;
        this.applicationDtoMapper = applicationDtoMapper;
        this.turnOrchestrationService = turnOrchestrationService;
        this.gameFinalizationService = gameFinalizationService;
    }

    /**
     * Handles GameStartedEvent by notifying clients and coordinating turn infrastructure.
     * @param event the game started event
     */
    @EventListener
    public void handleGameStarted(GameStartedEvent event) {
        Game game = gameRepository.getGame();
        if (game != null && game.getId().equals(event.getGameId())) {
            notificationService.notifyGameStarted(applicationDtoMapper.mapToGameStateDTO(game));
            turnOrchestrationService.onTurnStarted(game.getCurrentPlayer().getId());
        }
    }

    /**
     * Handles NextTreasureAssignedEvent by notifying the specific player.
     * This is a domain event because treasure assignment is an automatic consequence
     * of collecting a treasure - part of the core game rules.
     * @param event the next treasure assigned event
     */
    @EventListener
    public void handleNextTreasureAssigned(NextTreasureAssignedEvent event) {
        notificationService.sendNextTreasure(
                event.getPlayerId(),
                applicationDtoMapper.mapToTreasureDTO(event.getNextTreasure())
        );
    }

    /**
     * Handles TurnAdvancedEvent by coordinating turn infrastructure.
     * Domain decided turn should advance; TurnCoordinator handles timers, notifications, and AI.
     * @param event the turn advanced event
     */
    @EventListener
    public void handleTurnAdvanced(TurnAdvancedEvent event) {
        log.debug("Turn advanced from {} to {}", event.getPreviousPlayerId(), event.getCurrentPlayerId());
        turnOrchestrationService.onTurnStarted(event.getCurrentPlayerId());
    }

    /**
     * Handles GameFinishedEvent by coordinating game completion infrastructure.
     * Domain decided game is finished; GameCompletionCoordinator handles cleanup and notifications.
     * @param event the game finished event
     */
    @EventListener
    public void handleGameFinished(GameFinishedEvent event) {
        Game game = gameRepository.getGame();
        if (game != null && game.getId().equals(event.getGameId())) {
            log.debug("Game finished, winner: {}", event.getWinnerId());
            gameFinalizationService.onGameFinished(game);
        }
    }
}

