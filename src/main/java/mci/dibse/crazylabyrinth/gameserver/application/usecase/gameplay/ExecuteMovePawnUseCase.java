package mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay;

import mci.dibse.crazylabyrinth.gameserver.application.command.MovePawnCommand;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.exception.ApplicationException;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameEndOrchestrationService;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameLockService;
import mci.dibse.crazylabyrinth.gameserver.application.service.TurnInitializationService;
import mci.dibse.crazylabyrinth.gameserver.domain.event.NextTreasureAssignedEvent;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Executes a pawn move action, delegating logic to the domain model and publishing events.
 */
@Service
public class ExecuteMovePawnUseCase {

    private static final Logger log = LoggerFactory.getLogger(ExecuteMovePawnUseCase.class);

    private final GameRepositoryPort gameRepository;
    private final DomainEventPublisher domainEventPublisher;
    private final GameLockService gameLockService;
    private final TurnInitializationService turnInitializationService;
    private final GameEndOrchestrationService gameEndOrchestrationService;


    /**
     * Constructs the use case with required dependencies.
     *
     * @param gameRepository Repository for accessing and saving game state.
     * @param domainEventPublisher Publisher for domain events.
     * @param gameLockService Service for game-level locking to prevent race conditions.
     * @param turnInitializationService Orchestrator for turn initialization sequence.
     * @param gameEndOrchestrationService Orchestrator for game end sequence.
     */
    public ExecuteMovePawnUseCase(
            GameRepositoryPort gameRepository,
            DomainEventPublisher domainEventPublisher,
            GameLockService gameLockService,
            TurnInitializationService turnInitializationService,
            GameEndOrchestrationService gameEndOrchestrationService) {
        this.gameRepository = gameRepository;
        this.domainEventPublisher = domainEventPublisher;
        this.gameLockService = gameLockService;
        this.turnInitializationService = turnInitializationService;
        this.gameEndOrchestrationService = gameEndOrchestrationService;
    }

    /**
     * Executes the move pawn use case.
     * <p>
     * Wrapped with game-level lock to prevent race conditions when multiple threads
     * (AI turns, timers, WebSocket messages) attempt concurrent game modifications.
     * </p>
     * @param playerId ID of the player
     * @param cmd Move pawn command
     * @throws ApplicationException if game not initialized
     */
    public void execute(String playerId, MovePawnCommand cmd) {
        gameLockService.executeWithLock(() -> {
            Game game = getGameOrThrow();

            Coordinates target = cmd.targetCoordinates();
            log.debug("Executing pawn move: playerId={}, target=({},{})",
                    playerId, target.row(), target.column());

            game.executeMove(playerId, target);

            gameRepository.save(game);

            if (game.getWinner() != null) {
                log.info("Player won the game: winnerId={}", game.getWinner().getId());

                domainEventPublisher.publishEventsFrom(game);
                gameEndOrchestrationService.orchestrateGameEnd(game);
            } else {
                List<NextTreasureAssignedEvent> nextTreasureEvents = game.getDomainEvents().stream()
                        .filter(e -> e instanceof NextTreasureAssignedEvent)
                        .map(e -> (NextTreasureAssignedEvent) e)
                        .collect(Collectors.toList());

                domainEventPublisher.publishEventsFrom(game);
                turnInitializationService.orchestrateTurnAdvance(game, nextTreasureEvents);
            }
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