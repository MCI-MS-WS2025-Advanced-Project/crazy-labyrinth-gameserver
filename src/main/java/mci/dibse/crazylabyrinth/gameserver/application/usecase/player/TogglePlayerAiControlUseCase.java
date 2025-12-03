package mci.dibse.crazylabyrinth.gameserver.application.usecase.player;

import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerControlStrategyChangedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.model.enums.PlayerControlStrategy;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerSessionService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.springframework.stereotype.Service;

/**
 * Use case for toggling AI control for a player.
 * Switches player between human and AI control strategies.
 * Follows single responsibility: orchestrates the AI control toggle flow.
 */
@Service
public class TogglePlayerAiControlUseCase {

    private final GameRepositoryPort gameRepository;
    private final PlayerSessionService playerSessionService;
    private final ApplicationEventPublisher applicationEventPublisher;

    public TogglePlayerAiControlUseCase(
            GameRepositoryPort gameRepository,
            PlayerSessionService playerSessionService,
            ApplicationEventPublisher applicationEventPublisher) {
        this.gameRepository = gameRepository;
        this.playerSessionService = playerSessionService;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    /**
     * Executes the toggle AI control use case.
     * @param playerId ID of the player
     * @param enabled true to enable AI, false to disable
     */
    public void execute(String playerId, boolean enabled) {
        Game game = gameRepository.getGame();
        if (game == null) {
            return;
        }

        PlayerControlStrategy strategy = enabled
                ? PlayerControlStrategy.AI
                : PlayerControlStrategy.HUMAN;

        playerSessionService.setControlStrategy(playerId, strategy);

        applicationEventPublisher.publish(new PlayerControlStrategyChangedEvent(playerId, strategy));
    }
}

