package mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay;

import mci.dibse.crazylabyrinth.gameserver.application.command.PushTileCommand;
import mci.dibse.crazylabyrinth.gameserver.application.event.GameSnapshot;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.exception.ApplicationException;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Executes a tile push action, delegating logic to the domain model and publishing events.
 */
@Service
public class ExecutePushTileUseCase {

    private static final Logger log = LoggerFactory.getLogger(ExecutePushTileUseCase.class);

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
    public ExecutePushTileUseCase(
            GameRepositoryPort gameRepository,
            DomainEventPublisher domainEventPublisher,
            ApplicationEventPublisher applicationEventPublisher) {
        this.gameRepository = gameRepository;
        this.domainEventPublisher = domainEventPublisher;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    /**
     * Executes the push tile use case.
     * @param playerId ID of the player
     * @param cmd Push tile command
     * @throws ApplicationException if game not initialized
     */
    public void execute(String playerId, PushTileCommand cmd) {
        Game game = getGameOrThrow();

        log.debug("Executing tile push: playerId={}, index={}, direction={}",
                playerId, cmd.rowOrColIndex(), cmd.direction());

        game.executePush(playerId, cmd.rowOrColIndex(), cmd.direction());

        gameRepository.save(game);

        domainEventPublisher.publishEventsFrom(game);
        applicationEventPublisher.publish(new GameSnapshot(game, GameSnapshot.Type.UPDATE));
    }

    private Game getGameOrThrow() {
        Game game = gameRepository.getGame();
        if (game == null) {
            throw new ApplicationException("Game not initialized.");
        }
        return game;
    }
}
