package mci.dibse.crazylabyrinth.gameserver.application.event.handler;

import mci.dibse.crazylabyrinth.gameserver.application.service.GameStateDTOMapper;
import mci.dibse.crazylabyrinth.gameserver.application.service.NotificationService;
import mci.dibse.crazylabyrinth.gameserver.domain.event.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepository;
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

    private final NotificationService notificationService;
    private final GameRepository gameRepository;
    private final GameStateDTOMapper dtoMapper;

    public DomainEventHandler(
            NotificationService notificationService,
            GameRepository gameRepository,
            GameStateDTOMapper dtoMapper) {
        this.notificationService = notificationService;
        this.gameRepository = gameRepository;
        this.dtoMapper = dtoMapper;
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
     * Handles GameStateChangedEvent by notifying clients of game state update.
     * This is the single point where game state updates are sent to clients,
     * preventing multiple notifications per action.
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
     * Handles PlayerAiControlToggledEvent to send specific disconnection notification.
     * Note: Game state update is handled by GameStateChangedEvent.
     * @param event the player AI control toggled event
     */
    @EventListener
    public void handlePlayerAiControlToggled(PlayerAiControlToggledEvent event) {
        Game game = gameRepository.getGame();
        if (game != null && game.getId().equals(event.getGameId())) {
            // If AI was enabled (player disconnected), notify specifically about disconnection
            if (event.isAiEnabled()) {
                notificationService.notifyPlayerDisconnected(event.getPlayerId());
            }
        }
    }
}

