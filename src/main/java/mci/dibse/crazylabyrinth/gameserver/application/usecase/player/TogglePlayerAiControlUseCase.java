package mci.dibse.crazylabyrinth.gameserver.application.usecase.player;

import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerControlStrategyChangedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.model.enums.PlayerControlStrategy;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerContextService;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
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
     * Constructs a TogglePlayerAiControlUseCase with required dependencies.
     * @param gameRepository repository for game state
     * @param playerContextService unified service for player context
     * @param applicationEventPublisher event publisher
     */
    public TogglePlayerAiControlUseCase(
            GameRepositoryPort gameRepository,
            PlayerContextService playerContextService,
            ApplicationEventPublisher applicationEventPublisher) {
        this.gameRepository = gameRepository;
        this.playerContextService = playerContextService;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    /**
     * Executes the toggle AI control use case.
     * <p>
     * Updates the player's control strategy to either AI or HUMAN and publishes
     * an event to notify clients of the change.
     * </p>
     * @param playerId the ID of the player
     * @param enabled true to enable AI control, false for human control
     */
    public void execute(String playerId, boolean enabled) {
        throwIfGameNotInitialized();

        PlayerControlStrategy strategy = enabled
                ? PlayerControlStrategy.AI
                : PlayerControlStrategy.HUMAN;

        playerContextService.setControlStrategy(playerId, strategy);

        applicationEventPublisher.publish(new PlayerControlStrategyChangedEvent(playerId, strategy));
    }

    private void throwIfGameNotInitialized() {
        Game game = gameRepository.getGame();
        if (game == null) {
            throw new GameException.GeneralGameException("Game not initialized.");
        }
    }
}
