package mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay;

import mci.dibse.crazylabyrinth.gameserver.application.command.MovePawnCommand;
import mci.dibse.crazylabyrinth.gameserver.application.event.GameSnapshot;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.springframework.stereotype.Service;

/**
 * Executes a pawn move action, delegating logic to the domain model and publishing events.
 */
@Service
public class ExecuteMovePawnUseCase {

    private final GameRepositoryPort gameRepository;
    private final DomainEventPublisher domainEventPublisher;

    /**
     * Constructs the use case with required dependencies.
     *
     * @param gameRepository Repository for accessing and saving game state.
     * @param domainEventPublisher Publisher for domain events.
     */
    public ExecuteMovePawnUseCase(
            GameRepositoryPort gameRepository,
            DomainEventPublisher domainEventPublisher) {
        this.gameRepository = gameRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    /**
     * Executes the move pawn use case.
     * @param playerId ID of the player
     * @param cmd Move pawn command
     * @throws GameException.GeneralGameException if game not initialized
     */
    public void execute(String playerId, MovePawnCommand cmd) {
        Game game = getGameOrThrow();

        Coordinates target = cmd.targetCoordinates();
        game.executeMove(playerId, target);

        gameRepository.save(game);

        //TODO we potentially want to publish a snapshot if game ends here

        domainEventPublisher.publishEventsFrom(game);
    }

    private Game getGameOrThrow() {
        Game game = gameRepository.getGame();
        if (game == null) {
            throw new GameException.GeneralGameException("Game not initialized.");
        }
        return game;
    }
}