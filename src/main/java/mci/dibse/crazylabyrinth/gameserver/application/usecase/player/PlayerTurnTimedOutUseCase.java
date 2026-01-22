package mci.dibse.crazylabyrinth.gameserver.application.usecase.player;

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
 * Use case for handling player turn timeout.
 * <p>
 * When a player's turn time expires, their turn is skipped and the game
 * advances to the next player. The player remains in the game.
 * </p>
 */
@Service
public class PlayerTurnTimedOutUseCase {

    private static final Logger log = LoggerFactory.getLogger(PlayerTurnTimedOutUseCase.class);

    /**
     * Repository for persisting and retrieving game state.
     */
    private final GameRepositoryPort gameRepository;

    /**
     * Publisher for domain events.
     */
    private final DomainEventPublisher domainEventPublisher;

    /**
     * Publisher for application events.
     */
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * Service for game-level locking to prevent race conditions.
     */
    private final GameLockService gameLockService;

    /**
     * Constructs a PlayerTurnTimedOutUseCase with required dependencies.
     * @param gameRepository repository for game state
     * @param domainEventPublisher publisher for domain events
     * @param applicationEventPublisher publisher for application events
     * @param gameLockService service for game-level locking to prevent race conditions
     */
    public PlayerTurnTimedOutUseCase(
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
     * Executes the turn timeout use case.
     * <p>
     * Validates that the game is in progress and the specified player is the current player,
     * then skips their turn and advances to the next player. The player remains in the game.
     * Publishes domain and application events to trigger turn start and game state updates.
     * </p>
     * <p>
     * Wrapped with game-level lock to prevent race conditions.
     * </p>
     * @param playerId the ID of the player whose turn timed out
     */
    public void execute(String playerId) {
        log.debug("Processing turn timeout for player: playerId={}", playerId);

        gameLockService.executeWithLock(() -> {
            Game game = gameRepository.getGame();

            if (game == null || game.getStatus() != GameStatus.IN_PROGRESS) {
                log.debug("No active game or game not in progress, ignoring timeout");
                return;
            }

            if (!game.getCurrentPlayer().getId().equals(playerId)) {
                log.debug("Player is no longer current player, ignoring timeout: playerId={}", playerId);
                return;
            }

            log.info("Player turn timed out, skipping to next player: playerId={}", playerId);

            game.skipTurn(playerId);

            gameRepository.save(game);
            domainEventPublisher.publishEventsFrom(game);

            applicationEventPublisher.publish(new GameSnapshot(game, GameSnapshot.Type.UPDATE));
        });
    }
}
