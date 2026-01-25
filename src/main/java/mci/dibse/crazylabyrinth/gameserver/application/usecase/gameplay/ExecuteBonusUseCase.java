package mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay;

import mci.dibse.crazylabyrinth.gameserver.application.command.UseBeamCommand;
import mci.dibse.crazylabyrinth.gameserver.application.command.UsePushFixedCommand;
import mci.dibse.crazylabyrinth.gameserver.application.event.GameSnapshot;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.exception.ApplicationException;
import mci.dibse.crazylabyrinth.gameserver.application.mapper.ApplicationDTOMapper;
import mci.dibse.crazylabyrinth.gameserver.application.port.NotificationServicePort;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameEndOrchestrationService;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameLockService;
import mci.dibse.crazylabyrinth.gameserver.domain.event.NextTreasureAssignedEvent;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Executes bonus actions, including Beam, Swap, Push Fixed, and Push Twice.
 */
@Service
public class ExecuteBonusUseCase {

    private static final Logger log = LoggerFactory.getLogger(ExecuteBonusUseCase.class);

    private final GameRepositoryPort gameRepository;
    private final DomainEventPublisher domainEventPublisher;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final GameLockService gameLockService;
    private final GameEndOrchestrationService gameEndOrchestrationService;
    private final NotificationServicePort notificationService;
    private final ApplicationDTOMapper applicationDtoMapper;

    /**
     * Constructs the use case with required dependencies.
     *
     * @param gameRepository Repository for accessing and saving game state.
     * @param domainEventPublisher Publisher for domain events.
     * @param applicationEventPublisher Publisher for application events.
     * @param gameLockService Service for game-level locking to prevent race conditions.
     * @param gameEndOrchestrationService Orchestrator for game end sequence.
     * @param notificationService Service for sending notifications to clients.
     * @param applicationDtoMapper Mapper for converting domain models to DTOs.
     */
    public ExecuteBonusUseCase(
            GameRepositoryPort gameRepository,
            DomainEventPublisher domainEventPublisher,
            ApplicationEventPublisher applicationEventPublisher,
            GameLockService gameLockService,
            GameEndOrchestrationService gameEndOrchestrationService,
            NotificationServicePort notificationService,
            ApplicationDTOMapper applicationDtoMapper) {
        this.gameRepository = gameRepository;
        this.domainEventPublisher = domainEventPublisher;
        this.applicationEventPublisher = applicationEventPublisher;
        this.gameLockService = gameLockService;
        this.gameEndOrchestrationService = gameEndOrchestrationService;
        this.notificationService = notificationService;
        this.applicationDtoMapper = applicationDtoMapper;
    }

    /**
     * Executes the Beam bonus use case.
     * <p>
     * Wrapped with game-level lock to prevent race conditions.
     * </p>
     * @param playerId ID of the player
     * @param cmd Use beam command
     * @throws ApplicationException if game not initialized
     */
    public void executeBeam(String playerId, UseBeamCommand cmd) {
        gameLockService.executeWithLock(() -> {
            Game game = getGameOrThrow();

            log.info("Executing BEAM bonus: playerId={}, target=({},{})",
                    playerId, cmd.targetCoordinates().row(), cmd.targetCoordinates().column());

            game.executeBeamBonus(playerId, cmd.targetCoordinates());

            saveAndPublishEvents(game);
        });
    }

    /**
     * Executes the Swap bonus use case.
     * <p>
     * Wrapped with game-level lock to prevent race conditions.
     * </p>
     * @param playerId ID of the acting player
     * @param targetPlayerId ID of the target player
     * @throws ApplicationException if game not initialized
     */
    public void executeSwap(String playerId, String targetPlayerId) {
        gameLockService.executeWithLock(() -> {
            Game game = getGameOrThrow();

            log.info("Executing SWAP bonus: playerId={}, targetPlayerId={}", playerId, targetPlayerId);

            game.executeSwapBonus(playerId, targetPlayerId);

            saveAndPublishEvents(game);
        });
    }

    /**
     * Executes the Push Fixed bonus use case.
     * <p>
     * Wrapped with game-level lock to prevent race conditions.
     * </p>
     * @param playerId ID of the player
     * @param cmd Use push fixed command
     * @throws ApplicationException if game not initialized
     */
    public void executePushFixed(String playerId, UsePushFixedCommand cmd) {
        gameLockService.executeWithLock(() -> {
            Game game = getGameOrThrow();

            log.info("Executing PUSH_FIXED bonus: playerId={}, index={}, direction={}",
                    playerId, cmd.rowOrColIndex(), cmd.direction());

            game.executePushFixedBonus(playerId, cmd.rowOrColIndex(), cmd.direction());

            saveAndPublishEvents(game);
        });
    }

    /**
     * Executes the Push Twice bonus use case.
     * <p>
     * Wrapped with game-level lock to prevent race conditions.
     * </p>
     * @param playerId ID of the player
     * @throws ApplicationException if game not initialized
     */
    public void executePushTwice(String playerId) {
        gameLockService.executeWithLock(() -> {
            Game game = getGameOrThrow();

            log.info("Executing PUSH_TWICE bonus: playerId={}", playerId);

            game.executePushTwiceBonus(playerId);

            saveAndPublishEvents(game);
        });
    }

    private Game getGameOrThrow() {
        Game game = gameRepository.getGame();
        if (game == null) {
            throw new ApplicationException("Game not initialized.");
        }
        return game;
    }

    private void saveAndPublishEvents(Game game) {
        gameRepository.save(game);

        List<NextTreasureAssignedEvent> nextTreasureEvents = game.getDomainEvents().stream()
                .filter(e -> e instanceof NextTreasureAssignedEvent)
                .map(e -> (NextTreasureAssignedEvent) e)
                .toList();

        domainEventPublisher.publishEventsFrom(game);

        if (game.getWinner() != null) {
            log.info("Player won the game via bonus: winnerId={}", game.getWinner().getId());
            gameEndOrchestrationService.orchestrateGameEnd(game);
        } else {
            log.debug("Publishing game snapshot after bonus execution.");
            applicationEventPublisher.publish(new GameSnapshot(game, GameSnapshot.Type.UPDATE));

            sendNextTreasureNotifications(nextTreasureEvents);
        }
    }

    /**
     * Sends NextTreasure notifications to players.
     *
     * @param nextTreasureEvents the events containing treasure assignments
     */
    private void sendNextTreasureNotifications(List<NextTreasureAssignedEvent> nextTreasureEvents) {
        if (nextTreasureEvents == null || nextTreasureEvents.isEmpty()) {
            return;
        }

        log.debug("Sending {} NextTreasure notifications", nextTreasureEvents.size());
        for (NextTreasureAssignedEvent event : nextTreasureEvents) {
            notificationService.sendNextTreasure(
                    event.getPlayerId(),
                    applicationDtoMapper.mapToTreasureDTO(event.getNextTreasure())
            );
        }
    }
}

