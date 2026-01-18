package mci.dibse.crazylabyrinth.gameserver.application.usecase.game;

import mci.dibse.crazylabyrinth.gameserver.application.event.GameFinalizationEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.GameSnapshot;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameLockService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Use case for handling the expiration of the game timer.
 */
@Service
public class GameTimerExpiredUseCase {

    private static final Logger log = LoggerFactory.getLogger(GameTimerExpiredUseCase.class);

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
    public GameTimerExpiredUseCase(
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
     * Executes the use case to handle game timer expiration.
     * If the game is in progress, it forces the game to finish early.
     * <p>
     * Wrapped with game-level lock to prevent race conditions.
     * </p>
     */
    public void execute() {
        log.info("Game timer expired - processing timeout");

        gameLockService.executeWithLock(() -> {
            Game game = gameRepository.getGame();

            if (game == null || game.getStatus() != GameStatus.IN_PROGRESS) {
                log.debug("No active game in progress, ignoring timer expiration");
                return;
            }

            log.info("Forcing game to finish early due to timer expiration: gameId={}", game.getId());

            game.finishGameEarly();
            gameRepository.save(game);

            domainEventPublisher.publishEventsFrom(game);
            applicationEventPublisher.publish(new GameSnapshot(game, GameSnapshot.Type.UPDATE));
            applicationEventPublisher.publish(new GameFinalizationEvent(game.getId()));

            log.info("Game finished early: gameId={}, winnerId={}",
                    game.getId(), game.getWinner() != null ? game.getWinner().getId() : "none");
        });
    }
}