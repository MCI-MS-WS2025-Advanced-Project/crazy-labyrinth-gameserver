package mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay;

import mci.dibse.crazylabyrinth.gameserver.application.event.GameSnapshot;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.springframework.stereotype.Service;

@Service
public class ExecuteRotateTileUseCase {
    private final GameRepositoryPort gameRepository;
    private final DomainEventPublisher domainEventPublisher;
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * Constructs the use case with required dependencies.
     *
     * @param gameRepository Repository for accessing and saving game state.
     * @param domainEventPublisher Publisher for domain events.
     * @param applicationEventPublisher Publisher for application events.
     */
    public ExecuteRotateTileUseCase(
            GameRepositoryPort gameRepository,
            DomainEventPublisher domainEventPublisher,
            ApplicationEventPublisher applicationEventPublisher) {
        this.gameRepository = gameRepository;
        this.domainEventPublisher = domainEventPublisher;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    /**
     * Executes the rotate tile use case.
     * @param playerId ID of the player
     * @throws GameException.GeneralGameException if game not initialized
     */
    public void execute(String playerId) {
        Game game = getGameOrThrow();

        game.rotateTileClockwise(playerId);

        gameRepository.save(game);
        domainEventPublisher.publishEventsFrom(game);

        applicationEventPublisher.publish(new GameSnapshot(game, GameSnapshot.Type.UPDATE));
    }

    private Game getGameOrThrow() {
        Game game = gameRepository.getGame();
        if (game == null) {
            throw new GameException.GeneralGameException("Game not initialized.");
        }
        return game;
    }
}
