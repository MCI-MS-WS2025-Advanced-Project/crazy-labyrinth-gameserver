package mci.dibse.crazylabyrinth.gameserver.application.event.handler;

import mci.dibse.crazylabyrinth.gameserver.application.event.*;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameLifecycleService;
import mci.dibse.crazylabyrinth.gameserver.application.mapper.ApplicationDTOMapper;
import mci.dibse.crazylabyrinth.gameserver.application.port.NotificationServicePort;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerConnectionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Handles application events and triggers appropriate notifications.
 */
@Component
public class ApplicationEventHandler {

    private static final Logger log = LoggerFactory.getLogger(ApplicationEventHandler.class);

    private final NotificationServicePort notificationService;
    private final ApplicationDTOMapper applicationDtoMapper;
    private final GameLifecycleService gameLifecycleService;
    private final PlayerConnectionService playerConnectionService;

    public ApplicationEventHandler(
            NotificationServicePort notificationService,
            ApplicationDTOMapper applicationDtoMapper,
            GameLifecycleService gameLifecycleService,
            PlayerConnectionService playerConnectionService) {
        this.notificationService = notificationService;
        this.applicationDtoMapper = applicationDtoMapper;
        this.gameLifecycleService = gameLifecycleService;
        this.playerConnectionService = playerConnectionService;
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
                new mci.dibse.crazylabyrinth.gameserver.application.dto.notification.PlayerTurn(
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
     * Event already contains DTO, so no mapping is needed.
     * @param event the game over notification event
     */
    @EventListener
    public void handleGameOverNotification(GameOverNotificationEvent event) {
        notificationService.notifyGameOver(event.getGameOverData());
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
     * Delegates to GameLifecycleService for orchestration.
     * @param event the game timer expired event
     */
    @EventListener
    public void handleGameTimerExpired(GameTimerExpiredEvent event) {
        log.debug("Game timer expired");
        gameLifecycleService.onGameTimerExpired();
    }

    /**
     * Handles TurnTimerExpiredEvent by treating it as a player timeout.
     * This is an application-level infrastructure concern (timers).
     * When a player times out, we disconnect them, which triggers AI control.
     * Delegates to PlayerConnectionService for orchestration.
     * @param event the turn timer expired event
     */
    @EventListener
    public void handleTurnTimerExpired(TurnTimerExpiredEvent event) {
        log.debug("Turn timer expired for player: {}", event.getPlayerId());
        playerConnectionService.handleTurnTimeout(event.getPlayerId());
    }

}

