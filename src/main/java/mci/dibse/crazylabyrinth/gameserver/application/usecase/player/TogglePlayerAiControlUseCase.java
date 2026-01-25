package mci.dibse.crazylabyrinth.gameserver.application.usecase.player;

import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerInfoChangedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.exception.ApplicationException;
import mci.dibse.crazylabyrinth.gameserver.application.model.enums.PlayerControlStrategy;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameLockService;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerContextService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Use case for toggling AI control of a player.
 * <p>
 * Switches a player's control strategy between human and AI control.
 * Updates session state and publishes events to notify clients of the change.
 * </p>
 */
@Service
public class TogglePlayerAiControlUseCase {

    private static final Logger log = LoggerFactory.getLogger(TogglePlayerAiControlUseCase.class);

    /**
     * Repository for persisting and retrieving game state.
     */
    private final GameRepositoryPort gameRepository;

    /**
     * Service for managing unified player context.
     */
    private final PlayerContextService playerContextService;

    /**
     * Event publisher for publishing application events.
     */
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * Service for game-level locking to prevent race conditions.
     */
    private final GameLockService gameLockService;

    /**
     * Constructs a TogglePlayerAiControlUseCase with required dependencies.
     * @param gameRepository repository for game state
     * @param playerContextService unified service for player context
     * @param applicationEventPublisher event publisher
     * @param gameLockService service for game-level locking to prevent race conditions
     */
    public TogglePlayerAiControlUseCase(
            GameRepositoryPort gameRepository,
            PlayerContextService playerContextService,
            ApplicationEventPublisher applicationEventPublisher,
            GameLockService gameLockService) {
        this.gameRepository = gameRepository;
        this.playerContextService = playerContextService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.gameLockService = gameLockService;
    }

    /**
     * Executes the toggle AI control use case.
     * <p>
     * Updates the player's control strategy to either AI or HUMAN and publishes
     * an event to notify clients of the change.
     * </p>
     * <p>
     * Wrapped with game-level lock to prevent race conditions.
     * </p>
     * @param playerId the ID of the player
     * @param enabled true to enable AI control, false for human control
     * @throws ApplicationException if game is not initialized
     */
    public void execute(String playerId, boolean enabled) {
        gameLockService.executeWithLock(() -> {
            Game game = getGameOrThrow();

            var player = game.getPlayer(playerId);

            PlayerControlStrategy strategy = enabled
                    ? PlayerControlStrategy.AI
                    : PlayerControlStrategy.HUMAN;

            log.info("Toggling player AI control: playerId={}, enabled={}, strategy={}",
                    playerId, enabled, strategy);

            playerContextService.setControlStrategy(player.getId(), strategy);

            applicationEventPublisher.publish(new PlayerInfoChangedEvent(player));
        });
    }

    private Game getGameOrThrow() {
        Game game = gameRepository.getGame();
        if (game == null) {
            throw new ApplicationException("Game not initialized.");
        }
        return game;
    }
}