package mci.dibse.crazylabyrinth.gameserver.application.usecase.player;

import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerInfoChangedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.model.enums.PlayerControlStrategy;
import mci.dibse.crazylabyrinth.gameserver.application.service.ApplicationLifecycleService;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerContextService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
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
public class DisconnectPlayerGameUseCase {

    /**
     * Repository for persisting and retrieving game state.
     */
    private final GameRepositoryPort gameRepository;

    /**
     * Service for managing unified player context.
     */
    private final PlayerContextService playerContextService;

    /**
     * Publisher for publishing application events.
     */
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * Coordinator for application lifecycle transitions.
     */
    private final ApplicationLifecycleService lifecycleCoordinator;

    /**
     * Constructs a HandlePlayerDisconnectionUseCase with required dependencies.
     * @param gameRepository repository for game state
     * @param playerContextService unified service for player context
     * @param applicationEventPublisher publisher for application events
     * @param lifecycleCoordinator coordinator for lifecycle transitions
     */
    public DisconnectPlayerGameUseCase(
            GameRepositoryPort gameRepository,
            PlayerContextService playerContextService,
            ApplicationEventPublisher applicationEventPublisher,
            ApplicationLifecycleService lifecycleCoordinator) {
        this.gameRepository = gameRepository;
        this.playerContextService = playerContextService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.lifecycleCoordinator = lifecycleCoordinator;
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

        if (!playerContextService.isConnected(playerId)) {
            return;
        }

        playerContextService.setConnected(playerId, false);
        playerContextService.setControlStrategy(playerId, PlayerControlStrategy.AI);

        lifecycleCoordinator.handlePlayerDisconnect();

        if (playerContextService.areAllPlayersDisconnected()) {
            return;
        }

        applicationEventPublisher.publish(new PlayerInfoChangedEvent(game.getPlayer(playerId)));
    }
}