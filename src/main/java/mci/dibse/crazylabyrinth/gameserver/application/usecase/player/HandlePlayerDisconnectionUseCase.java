package mci.dibse.crazylabyrinth.gameserver.application.usecase.player;

import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerDisconnectedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.model.enums.PlayerControlStrategy;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerSessionService;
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
     * Service for managing player session state.
     */
    private final PlayerSessionService playerSessionService;

    /**
     * Publisher for publishing application events.
     */
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * Publisher for publishing domain events.
     */
    private final DomainEventPublisher domainEventPublisher;

    /**
     * Constructs a HandlePlayerDisconnectionUseCase with required dependencies.
     * @param gameRepository repository for game state
     * @param playerSessionService service for session management
     * @param applicationEventPublisher publisher for application events
     * @param domainEventPublisher publisher for domain events
     */
    public HandlePlayerDisconnectionUseCase(
            GameRepositoryPort gameRepository,
            PlayerSessionService playerSessionService,
            ApplicationEventPublisher applicationEventPublisher,
            DomainEventPublisher domainEventPublisher) {
        this.gameRepository = gameRepository;
        this.playerSessionService = playerSessionService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.domainEventPublisher = domainEventPublisher;
    }

    /**
     * Executes the player disconnection use case during active gameplay.
     * @param playerId the ID of the disconnected player
     */
    public void execute(String playerId) {
        Game game = gameRepository.getGame();

        if (game == null || game.getStatus() != GameStatus.IN_PROGRESS) {
            return;
        }

        if (!playerSessionService.isConnected(playerId)) {
            return;
        }

        playerSessionService.setConnected(playerId, false);
        playerSessionService.setControlStrategy(playerId, PlayerControlStrategy.AI);
        applicationEventPublisher.publish(new PlayerDisconnectedEvent(playerId));

        if (shouldCancelGame()) {
            cancelGameDueToAllPlayersDisconnected(game);
        } else {
            gameRepository.save(game);
        }
    }

    /**
     * Checks if the game should be cancelled based on player connectivity.
     *
     * @return true if all players are disconnected and the game should be cancelled
     */
    private boolean shouldCancelGame() {
        return playerSessionService.areAllPlayersDisconnected();
    }

    /**
     * Cancels the game through the domain model when all players have disconnected.
     *
     * @param game the game to cancel
     */
    private void cancelGameDueToAllPlayersDisconnected(Game game) {
        game.cancel("All players disconnected");
        gameRepository.save(game);
        domainEventPublisher.publishEventsFrom(game);
    }
}