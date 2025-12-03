package mci.dibse.crazylabyrinth.gameserver.application.event.handler;

import mci.dibse.crazylabyrinth.gameserver.application.event.*;
import mci.dibse.crazylabyrinth.gameserver.application.mapper.ApplicationDTOMapper;
import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerTurn;
import mci.dibse.crazylabyrinth.gameserver.application.port.NotificationServicePort;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameCompletionCoordinator;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.player.HandlePlayerTimeoutUseCase;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Handles application events and triggers appropriate notifications and use cases.
 * Coordinates infrastructure concerns in response to application-level events.
 */
@Component
public class ApplicationEventHandler {

    private static final Logger log = LoggerFactory.getLogger(ApplicationEventHandler.class);

    private final NotificationServicePort notificationService;
    private final ApplicationDTOMapper applicationDtoMapper;
    private final GameCompletionCoordinator gameCompletionCoordinator;
    private final HandlePlayerTimeoutUseCase handlePlayerTimeoutUseCase;
    private final GameRepositoryPort gameRepository;

    public ApplicationEventHandler(
            NotificationServicePort notificationService,
            ApplicationDTOMapper applicationDtoMapper,
            GameCompletionCoordinator gameCompletionCoordinator,
            HandlePlayerTimeoutUseCase handlePlayerTimeoutUseCase,
            GameRepositoryPort gameRepository) {
        this.notificationService = notificationService;
        this.applicationDtoMapper = applicationDtoMapper;
        this.gameCompletionCoordinator = gameCompletionCoordinator;
        this.handlePlayerTimeoutUseCase = handlePlayerTimeoutUseCase;
        this.gameRepository = gameRepository;
    }

    /**
     * Handles LobbyStateChangedEvent by notifying all clients of the updated lobby state.
     * This is an application-level concern related to lobby management.
     * @param event the lobby state changed event
     */
    @EventListener
    public void handleLobbyStateChanged(LobbyStateChangedEvent event) {
        notificationService.notifyLobbyState(event.getPlayers());
    }

    /**
     * Handles PlayerConnectedEvent by sending connection acknowledgment and server info.
     * This is an application-level concern related to player connectivity.
     * @param event the player connected event
     */
    @EventListener
    public void handlePlayerConnected(PlayerConnectedEvent event) {
        notificationService.sendConnectAck(event.getNewPlayerId());
        notificationService.sendServerInfo(event.getNewPlayerId());
    }

    /**
     * Handles PlayerTurnStartedEvent by notifying all clients whose turn it is.
     * This event contains timer information which is an application-layer concern.
     * Event already contains DTOs, so no mapping is needed.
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
        gameCompletionCoordinator.onGameTimerExpired();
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


    //TODO Refactor Event
    /**
     * Handles GameStateUpdateRequiredEvent by broadcasting game state to all clients.
     * This consolidates multiple domain events into a single efficient notification.
     * This is an application-level concern (notification coordination), not domain logic.
     * @param event the game state update required event
     */
    @EventListener
    public void handleGameStateUpdateRequired(GameStateChangedEvent event) {
        mci.dibse.crazylabyrinth.gameserver.domain.model.Game game = gameRepository.getGame();
        if (game != null && game.getId().equals(event.getGameId())) {
            notificationService.notifyGameStateUpdate(applicationDtoMapper.mapToGameStateDTO(game));
        }
    }
}

