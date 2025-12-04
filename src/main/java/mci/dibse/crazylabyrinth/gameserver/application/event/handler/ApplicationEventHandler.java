package mci.dibse.crazylabyrinth.gameserver.application.event.handler;

import mci.dibse.crazylabyrinth.gameserver.application.event.*;
import mci.dibse.crazylabyrinth.gameserver.application.mapper.ApplicationDTOMapper;
import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerTurn;
import mci.dibse.crazylabyrinth.gameserver.application.port.NotificationServicePort;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameFinalizationService;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.player.HandlePlayerTimeoutUseCase;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Handler for application-level events and coordinator of related infrastructure concerns.
 * <p>
 * Listens for application events (lobbies, connections, notifications, timers) and
 * coordinates appropriate infrastructure responses such as client notifications and
 * service invocations.
 * </p>
 */
@Component
public class ApplicationEventHandler {

    /**
     * Logger for event handling diagnostics and errors.
     */
    private static final Logger log = LoggerFactory.getLogger(ApplicationEventHandler.class);

    /**
     * Port for sending notifications to connected clients.
     */
    private final NotificationServicePort notificationService;

    /**
     * Mapper for transforming application models to DTOs.
     */
    private final ApplicationDTOMapper applicationDtoMapper;

    /**
     * Service for coordinating game completion and finalization.
     */
    private final GameFinalizationService gameFinalizationService;

    /**
     * Use case for handling player timeout scenarios.
     */
    private final HandlePlayerTimeoutUseCase handlePlayerTimeoutUseCase;

    /**
     * Repository for accessing the current game state.
     */
    private final GameRepositoryPort gameRepository;

    /**
     * Constructs an ApplicationEventHandler with required dependencies.
     * @param notificationService port for sending notifications to clients
     * @param applicationDtoMapper mapper for application models
     * @param gameFinalizationService service for game completion
     * @param handlePlayerTimeoutUseCase use case for timeout handling
     * @param gameRepository repository for game state
     */
    public ApplicationEventHandler(
            NotificationServicePort notificationService,
            ApplicationDTOMapper applicationDtoMapper,
            GameFinalizationService gameFinalizationService,
            HandlePlayerTimeoutUseCase handlePlayerTimeoutUseCase,
            GameRepositoryPort gameRepository) {
        this.notificationService = notificationService;
        this.applicationDtoMapper = applicationDtoMapper;
        this.gameFinalizationService = gameFinalizationService;
        this.handlePlayerTimeoutUseCase = handlePlayerTimeoutUseCase;
        this.gameRepository = gameRepository;
    }

    /**
     * Handles LobbyStateChangedEvent by notifying all clients of the updated lobby state.
     *
     * @param event the lobby state changed event
     */
    @EventListener
    public void handleLobbyStateChanged(LobbyStateChangedEvent event) {
        notificationService.notifyLobbyState(event.getPlayers());
    }

    /**
     * Handles PlayerConnectedEvent by sending connection acknowledgment and server info.
     *
     * @param event the player connected event
     */
    @EventListener
    public void handlePlayerConnected(PlayerConnectedEvent event) {
        notificationService.sendConnectAck(event.getNewPlayerId());
        notificationService.sendServerInfo(event.getNewPlayerId());
    }

    /**
     * Handles PlayerTurnStartedEvent by notifying all clients whose turn it is.
     *
     * @param event the player turn started event
     */
    @EventListener
    public void handlePlayerTurnStarted(PlayerTurnStartedEvent event) {
        notificationService.notifyPlayerTurn(
                new PlayerTurn(
                        event.getCurrentPlayerId(),
                        event.getCurrentPlayerName(),
                        event.getSpareTile(),
                        event.getTurnTimeLimitSeconds()
                )
        );
    }

    /**
     * Handles GameOverNotificationEvent by notifying all clients of the final results.
     * This event contains ranking information which is calculated at the application layer.
     * Passes data directly without wrapper - refactored to eliminate GameOver model.
     * @param event the game over notification event
     */
    @EventListener
    public void handleGameOverNotification(GameOverNotificationEvent event) {
        notificationService.notifyGameOver(event.getWinnerId(), event.getRanking());
    }

    /**
     * Handles PlayerDisconnectedEvent by notifying all clients about the disconnection.
     * This is an application-level concern related to player connectivity.
     * @param event the player disconnected event
     */
    @EventListener
    public void handlePlayerDisconnected(PlayerDisconnectedEvent event) {
        notificationService.notifyPlayerDisconnected(event.getPlayerId());
    }

    /**
     * Handles GameTimerExpiredEvent by coordinating game completion.
     * This is an application-level infrastructure concern (timers).
     * Delegates to GameCompletionCoordinator for orchestration.
     * @param event the game timer expired event
     */
    @EventListener
    public void handleGameTimerExpired(GameTimerExpiredEvent event) {
        log.debug("Game timer expired");
        gameFinalizationService.onGameTimerExpired();
    }

    /**
     * Handles TurnTimerExpiredEvent by triggering turn timeout logic.
     * This is an application-level concern related to timer expiration.
     * Delegates to HandlePlayerTimeoutUseCase for orchestration.
     * @param event the turn timer expired event
     */
    @EventListener
    public void handleTurnTimerExpired(TurnTimerExpiredEvent event) {
        log.debug("Turn timer expired for player: {}", event.getPlayerId());
        handlePlayerTimeoutUseCase.execute(event.getPlayerId());
    }


    /**
     * Handles AchievementUnlockedEvent by notifying all clients.
     * This is an application-level concern as achievements are not part of the domain.
     * @param event the achievement unlocked event
     */
    @EventListener
    public void handleAchievementUnlocked(AchievementUnlockedEvent event) {
        log.debug("Achievement unlocked: {} for player {}", event.getAchievementType(), event.getPlayerId());
        notificationService.notifyAchievementUnlocked(event.getPlayerId(), event.getAchievementType());
    }

    /**
     * Handles GameStateChangedEvent by broadcasting game state to all clients.
     * This consolidates multiple domain events into a single efficient notification.
     * This is an application-level concern (notification coordination), not domain logic.
     * @param event the game state changed event
     */
    @EventListener
    public void handleGameStateChanged(GameStateChangedEvent event) {
        var game = gameRepository.getGame();
        if (game != null && game.getId().equals(event.getGameId())) {
            notificationService.notifyGameStateUpdate(applicationDtoMapper.mapToGameStateDTO(game));
        }
    }
}