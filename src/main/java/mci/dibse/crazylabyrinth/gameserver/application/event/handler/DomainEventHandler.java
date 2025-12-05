package mci.dibse.crazylabyrinth.gameserver.application.event.handler;

import mci.dibse.crazylabyrinth.gameserver.application.mapper.ApplicationDTOMapper;
import mci.dibse.crazylabyrinth.gameserver.application.port.NotificationServicePort;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameCleanupService;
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
 * Handler for domain events and coordinator of associated infrastructure concerns.
 * <p>
 * Listens for domain events from the game aggregate and coordinates appropriate
 * infrastructure responses such as client notifications and orchestration service invocations.
 * Delegates complex coordination to specialized services.
 * </p>
 */
@Component
public class DomainEventHandler {

    /**
     * Logger for event handling diagnostics and errors.
     */
    private static final Logger log = LoggerFactory.getLogger(DomainEventHandler.class);

    /**
     * Port for sending notifications to connected clients.
     */
    private final NotificationServicePort notificationService;

    /**
     * Repository for accessing the current game state.
     */
    private final GameRepositoryPort gameRepository;

    /**
     * Mapper for transforming application models to DTOs.
     */
    private final ApplicationDTOMapper applicationDtoMapper;

    /**
     * Service for coordinating turn infrastructure concerns.
     */
    private final TurnOrchestrationService turnOrchestrationService;

    /**
     * Service for coordinating game completion infrastructure.
     */
    private final GameFinalizationService gameFinalizationService;

    /**
     * Service for coordinating complete application cleanup.
     */
    private final GameCleanupService gameCleanupService;

    /**
     * Constructs a DomainEventHandler with required dependencies.
     * @param notificationService port for sending notifications to clients
     * @param gameRepository repository for game state
     * @param applicationDtoMapper mapper for application models
     * @param turnOrchestrationService service for turn coordination
     * @param gameFinalizationService service for game completion
     * @param gameCleanupService service for complete application cleanup
     */
    public DomainEventHandler(
            NotificationServicePort notificationService,
            GameRepositoryPort gameRepository,
            ApplicationDTOMapper applicationDtoMapper,
            TurnOrchestrationService turnOrchestrationService,
            GameFinalizationService gameFinalizationService,
            GameCleanupService gameCleanupService) {
        this.notificationService = notificationService;
        this.gameRepository = gameRepository;
        this.applicationDtoMapper = applicationDtoMapper;
        this.turnOrchestrationService = turnOrchestrationService;
        this.gameFinalizationService = gameFinalizationService;
        this.gameCleanupService = gameCleanupService;
    }

    /**
     * Handles GameStartedEvent by notifying clients and coordinating turn infrastructure.
     *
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
     *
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
     *
     * @param event the turn advanced event
     */
    @EventListener
    public void handleTurnAdvanced(TurnAdvancedEvent event) {
        log.debug("Turn advanced from {} to {}", event.getPreviousPlayerId(), event.getCurrentPlayerId());
        turnOrchestrationService.onTurnStarted(event.getCurrentPlayerId());
    }

    /**
     * Handles GameFinishedEvent by coordinating game completion infrastructure.
     *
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

    /**
     * Handles GameCancelledEvent by performing complete application state cleanup.
     *
     * @param event the game cancelled event
     */
    @EventListener
    public void handleGameCancelled(GameCancelledEvent event) {
        log.info("Game cancelled: {} - Reason: {}", event.getGameId(), event.getReason());
        gameCleanupService.performCompleteCleanup();
    }
}