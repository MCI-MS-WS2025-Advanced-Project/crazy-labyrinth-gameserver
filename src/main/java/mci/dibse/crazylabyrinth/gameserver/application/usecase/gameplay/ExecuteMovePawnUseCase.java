package mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay;

import mci.dibse.crazylabyrinth.gameserver.application.command.MovePawnCommand;
import mci.dibse.crazylabyrinth.gameserver.application.event.GameStateChangedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.springframework.stereotype.Service;

/**
 * Use case for executing a pawn move action.
 * Delegates business logic to domain model and publishes appropriate events.
 * Follows single responsibility: orchestrates the pawn move flow.
 * <p>
 * PathFindingService is now properly injected into the Game entity itself,
 * following DDD and Hexagonal Architecture principles.
 * </p>
 */
@Service
public class ExecuteMovePawnUseCase {

    private final GameRepositoryPort gameRepository;
    private final DomainEventPublisher domainEventPublisher;
    private final ApplicationEventPublisher applicationEventPublisher;

    public ExecuteMovePawnUseCase(
            GameRepositoryPort gameRepository,
            DomainEventPublisher domainEventPublisher,
            ApplicationEventPublisher applicationEventPublisher) {
        this.gameRepository = gameRepository;
        this.domainEventPublisher = domainEventPublisher;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    /**
     * Executes the move pawn use case.
     * Domain service is now called internally by Game entity - proper architecture.
     * @param playerId ID of the player
     * @param cmd Move pawn command
     * @throws GameException.GeneralGameException if game not initialized
     */
    public void execute(String playerId, MovePawnCommand cmd) {
        Game game = getGameOrThrow();

        Coordinates target = cmd.targetCoordinates();
        // Clean: Game entity uses its injected PathFindingService directly
        game.executeMove(playerId, target);

        gameRepository.save(game);
        domainEventPublisher.publishEventsFrom(game);

        applicationEventPublisher.publish(new GameStateChangedEvent(game.getId()));
    }

    private Game getGameOrThrow() {
        Game game = gameRepository.getGame();
        if (game == null) {
            throw new GameException.GeneralGameException("Game not initialized.");
        }
        return game;
    }
}

