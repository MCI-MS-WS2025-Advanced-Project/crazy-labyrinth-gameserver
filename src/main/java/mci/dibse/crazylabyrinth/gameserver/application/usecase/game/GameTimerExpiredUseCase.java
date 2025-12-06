package mci.dibse.crazylabyrinth.gameserver.application.usecase.game;

import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.springframework.stereotype.Service;

/**
 * Handles the expiration of the game timer by finishing the game early.
 * This use case is triggered when the overall game time limit is reached.
 */
@Service
public class GameTimerExpiredUseCase {

    private final GameRepositoryPort gameRepository;
    private final DomainEventPublisher domainEventPublisher;

    public GameTimerExpiredUseCase(
            GameRepositoryPort gameRepository,
            DomainEventPublisher domainEventPublisher) {
        this.gameRepository = gameRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    /**
     * Executes the game timer expired use case.
     * Forces the game to finish early when the time limit is reached.
     */
    public void execute() {
        Game game = gameRepository.getGame();

        if (game == null || game.getStatus() != GameStatus.IN_PROGRESS) {
            return;
        }

        game.finishGameEarly();
        gameRepository.save(game);
        domainEventPublisher.publishEventsFrom(game);
    }
}