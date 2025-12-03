package mci.dibse.crazylabyrinth.gameserver.application.usecase.player;

import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerDisconnectedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.model.enums.PlayerControlStrategy;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerSessionService;
import mci.dibse.crazylabyrinth.gameserver.application.port.TimerServicePort;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.springframework.stereotype.Service;

/**
 * Use case for handling player disconnection during active gameplay.
 * <p>
 * Switches a disconnected player to AI control to keep the game running.
 * If all players disconnect, the game is cancelled and cleanup is performed.
 * </p>
 */
@Service
public class HandlePlayerDisconnectionUseCase {

    /**
     * Repository for persisting and retrieving game state.
     */
    private final GameRepositoryPort gameRepository;

    /**
     * Service for managing game timers.
     */
    private final TimerServicePort timerService;

    /**
     * Service for managing player session state.
     */
    private final PlayerSessionService playerSessionService;

    /**
     * Publisher for publishing domain events.
     */
    private final DomainEventPublisher domainEventPublisher;

    /**
     * Publisher for publishing application events.
     */
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * Constructs a HandlePlayerDisconnectionUseCase with required dependencies.
     * @param gameRepository repository for game state
     * @param timerService service for timer management
     * @param playerSessionService service for session management
     * @param domainEventPublisher publisher for domain events
     * @param applicationEventPublisher publisher for application events
     */
    public HandlePlayerDisconnectionUseCase(
            GameRepositoryPort gameRepository,
            TimerServicePort timerService,
            PlayerSessionService playerSessionService,
            DomainEventPublisher domainEventPublisher,
            ApplicationEventPublisher applicationEventPublisher) {
        this.gameRepository = gameRepository;
        this.timerService = timerService;
        this.playerSessionService = playerSessionService;
        this.domainEventPublisher = domainEventPublisher;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    /**
     * Executes the player disconnection use case during active gameplay.
     * <p>
     * If the player is already AI-controlled, no action is taken.
     * Otherwise, the player is switched to AI control. If all players are now
     * AI-controlled, the game is cancelled.
     * </p>
     * @param playerId the ID of the disconnected player
     */
    public void execute(String playerId) {
        Game game = gameRepository.getGame();

        if (game == null || game.getStatus() != GameStatus.IN_PROGRESS) {
            return;
        }

        if (playerSessionService.isAiControlled(playerId)) {
            return;
        }

        playerSessionService.setControlStrategy(playerId, PlayerControlStrategy.AI);
        applicationEventPublisher.publish(new PlayerDisconnectedEvent(playerId));

        if (shouldCancelGame(game)) {
            cancelGameDueToAllPlayersDisconnected(game);
        } else {
            gameRepository.save(game);
        }
    }

    private boolean shouldCancelGame(Game game) {
        return playerSessionService.areAllPlayersAiControlled();
    }

    private void cancelGameDueToAllPlayersDisconnected(Game game) {
        game.cancel("All players disconnected");
        timerService.stopTurnTimer();
        timerService.stopGameTimer();
        playerSessionService.clearAll();
        domainEventPublisher.publishEventsFrom(game);
        gameRepository.save(game);
    }
}
