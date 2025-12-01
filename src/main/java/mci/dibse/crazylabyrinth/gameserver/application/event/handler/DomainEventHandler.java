package mci.dibse.crazylabyrinth.gameserver.application.event.handler;

import mci.dibse.crazylabyrinth.gameserver.application.service.NotificationService;
import mci.dibse.crazylabyrinth.gameserver.domain.event.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Handles domain events and triggers appropriate notifications.
 * Provides event-driven communication for domain state changes.
 */
@Component
public class DomainEventHandler {

    private final NotificationService notificationService;
    private final GameRepository gameRepository;

    public DomainEventHandler(NotificationService notificationService, GameRepository gameRepository) {
        this.notificationService = notificationService;
        this.gameRepository = gameRepository;
    }

    /**
     * Handles BoardShiftedEvent by notifying clients of game state update.
     * @param event the board shifted event
     */
    @EventListener
    public void handleBoardShifted(BoardShiftedEvent event) {
        Game game = gameRepository.getGame();
        if (game != null && game.getId().equals(event.getGameId())) {
            notificationService.notifyGameStateUpdate(game);
        }
    }

    /**
     * Handles PlayerMovedEvent by notifying clients of game state update.
     * @param event the player moved event
     */
    @EventListener
    public void handlePlayerMoved(PlayerMovedEvent event) {
        Game game = gameRepository.getGame();
        if (game != null && game.getId().equals(event.getGameId())) {
            notificationService.notifyGameStateUpdate(game);
        }
    }

    /**
     * Handles TreasureCollectedEvent by notifying the player of their next treasure.
     * @param event the treasure collected event
     */
    @EventListener
    public void handleTreasureCollected(TreasureCollectedEvent event) {
        // Notification already handled in service layer for next treasure
        // This is for potential future features like achievements
    }

    /**
     * Handles BonusCollectedEvent for potential achievements or statistics.
     * @param event the bonus collected event
     */
    @EventListener
    public void handleBonusCollected(BonusCollectedEvent event) {
        // This is for potential future features like achievements or statistics
    }

    /**
     * Handles GameFinishedEvent by notifying clients of game over.
     * @param event the game finished event
     */
    @EventListener
    public void handleGameFinished(GameFinishedEvent event) {
        Game game = gameRepository.getGame();
        if (game != null && game.getId().equals(event.getGameId())) {
            // Game over notification already handled by TurnManagementService
            // This is for potential future features like saving game history
        }
    }
}

