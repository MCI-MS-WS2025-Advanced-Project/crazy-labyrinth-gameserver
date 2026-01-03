package mci.dibse.crazylabyrinth.gameserver.application.usecase.game;

import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.springframework.stereotype.Service;

/**
 * Use case for handling the expiration of the game timer.
 */
@Service
public class GameTimerExpiredUseCase {

    private final GameRepositoryPort gameRepository;
    private final DomainEventPublisher domainEventPublisher;

    /**
     * Constructs the use case with required dependencies.
     *
     * @param gameRepository Repository for accessing and saving game state.
     * @param domainEventPublisher Publisher for domain events.
     */
    public GameTimerExpiredUseCase(
            GameRepositoryPort gameRepository,
            DomainEventPublisher domainEventPublisher) {
        this.gameRepository = gameRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    /**
     * Executes the use case to handle game timer expiration.
     * If the game is in progress, it forces the game to finish early.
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