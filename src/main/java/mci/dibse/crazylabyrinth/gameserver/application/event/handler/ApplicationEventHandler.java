package mci.dibse.crazylabyrinth.gameserver.application.event.handler;

import mci.dibse.crazylabyrinth.gameserver.application.event.GameOverNotificationEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.LobbyStateChangedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.NextTreasureAssignedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerTurnStartedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameStateDTOMapper;
import mci.dibse.crazylabyrinth.gameserver.application.service.NotificationService;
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

    private final NotificationService notificationService;
    private final GameStateDTOMapper dtoMapper;

    public ApplicationEventHandler(
            NotificationService notificationService,
            GameStateDTOMapper dtoMapper) {
        this.notificationService = notificationService;
        this.dtoMapper = dtoMapper;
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
     * Handles PlayerTurnStartedEvent by notifying all clients whose turn it is.
     * This event contains timer information which is an application-layer concern.
     * @param event the player turn started event
     */
    @EventListener
    public void handlePlayerTurnStarted(PlayerTurnStartedEvent event) {
        notificationService.notifyPlayerTurn(
                dtoMapper.mapToPlayerTurnDTO(
                        event.getCurrentPlayer(),
                        event.getSpareTile(),
                        event.getTurnTimeLimitSeconds()
                )
        );
    }

    /**
     * Handles NextTreasureAssignedEvent by sending a player their next treasure target.
     * This is an application concern related to player-specific notifications.
     * @param event the next treasure assigned event
     */
    @EventListener
    public void handleNextTreasureAssigned(NextTreasureAssignedEvent event) {
        notificationService.sendNextTreasure(event.getPlayerId(), event.getTreasure());
    }

    /**
     * Handles GameOverNotificationEvent by notifying all clients of the final results.
     * This event contains ranking information which is calculated at the application layer.
     * @param event the game over notification event
     */
    @EventListener
    public void handleGameOverNotification(GameOverNotificationEvent event) {
        notificationService.notifyGameOver(
                dtoMapper.mapToGameOverDTO(event.getWinner(), event.getRanking())
        );
    }

}

