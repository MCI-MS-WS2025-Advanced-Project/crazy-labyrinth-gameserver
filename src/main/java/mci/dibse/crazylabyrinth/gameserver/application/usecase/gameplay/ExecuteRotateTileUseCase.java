package mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay;

import mci.dibse.crazylabyrinth.gameserver.application.event.GameSnapshot;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.exception.ApplicationException;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameLockService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ExecuteRotateTileUseCase {

    private static final Logger log = LoggerFactory.getLogger(ExecuteRotateTileUseCase.class);

    private final GameRepositoryPort gameRepository;
    private final DomainEventPublisher domainEventPublisher;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final GameLockService gameLockService;

    /**
     * Constructs the use case with required dependencies.
     *
     * @param gameRepository Repository for accessing and saving game state.
     * @param domainEventPublisher Publisher for domain events.
     * @param applicationEventPublisher Publisher for application events.
     * @param gameLockService Service for game-level locking to prevent race conditions.
     */
    public ExecuteRotateTileUseCase(
            GameRepositoryPort gameRepository,
            DomainEventPublisher domainEventPublisher,
            ApplicationEventPublisher applicationEventPublisher,
            GameLockService gameLockService) {
        this.gameRepository = gameRepository;
        this.domainEventPublisher = domainEventPublisher;
        this.applicationEventPublisher = applicationEventPublisher;
        this.gameLockService = gameLockService;
    }

    /**
     * Executes the rotate tile use case.
     * <p>
     * Wrapped with game-level lock to prevent race conditions.
     * </p>
     * @param playerId ID of the player
     * @throws ApplicationException if game not initialized
     */
    public void execute(String playerId) {
        gameLockService.executeWithLock(() -> {
            Game game = getGameOrThrow();

            log.debug("Executing tile rotation: playerId={}", playerId);

            game.rotateTileClockwise(playerId);

            gameRepository.save(game);

            domainEventPublisher.publishEventsFrom(game);
            applicationEventPublisher.publish(new GameSnapshot(game, GameSnapshot.Type.UPDATE));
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
