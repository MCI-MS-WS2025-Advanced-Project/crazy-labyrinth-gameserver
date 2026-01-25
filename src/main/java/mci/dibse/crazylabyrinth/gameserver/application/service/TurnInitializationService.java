package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.event.GameSnapshot;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.mapper.ApplicationDTOMapper;
import mci.dibse.crazylabyrinth.gameserver.application.port.NotificationServicePort;
import mci.dibse.crazylabyrinth.gameserver.application.port.TimerServicePort;
import mci.dibse.crazylabyrinth.gameserver.domain.event.NextTreasureAssignedEvent;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

/**
 * Orchestrates the turn initialization sequence ensuring proper event ordering.
 * <p>
 * This orchestrator ensures the following timeline:
 * 1. Turn timer started
 * 2. GameSnapshot sent (with timer info)
 * 3. NextTreasure events sent
 * 4. AI check and execution (if applicable)
 * </p>
 * <p>
 * This ensures clients receive events in the correct order and AI is triggered
 * only after all client notifications have been sent.
 * </p>
 */
@Service
public class TurnInitializationService {

    private static final Logger log = LoggerFactory.getLogger(TurnInitializationService.class);

    private final GameRepositoryPort gameRepository;
    private final TimerServicePort timerService;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final NotificationServicePort notificationService;
    private final ApplicationDTOMapper applicationDtoMapper;
    private final AIPlayerService aiPlayerService;
    private final PlayerContextService playerContextService;
    private final GameLockService gameLockService;
    private final TaskScheduler taskScheduler;

    /**
     * Constructs the orchestrator with required dependencies.
     *
     * @param gameRepository repository for game state
     * @param timerService service for managing turn timers
     * @param applicationEventPublisher publisher for application events
     * @param notificationService service for sending notifications to clients
     * @param applicationDtoMapper mapper for converting domain models to DTOs
     * @param aiPlayerService service for executing AI player turns (lazy to break circular dependency)
     * @param playerContextService service for player context (AI, connection status)
     * @param gameLockService service for game-level locking
     * @param taskScheduler scheduler for deferring AI turn execution
     */
    public TurnInitializationService(
            GameRepositoryPort gameRepository,
            TimerServicePort timerService,
            ApplicationEventPublisher applicationEventPublisher,
            NotificationServicePort notificationService,
            ApplicationDTOMapper applicationDtoMapper,
            @Lazy AIPlayerService aiPlayerService,
            PlayerContextService playerContextService,
            GameLockService gameLockService,
            TaskScheduler taskScheduler) {
        this.gameRepository = gameRepository;
        this.timerService = timerService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.notificationService = notificationService;
        this.applicationDtoMapper = applicationDtoMapper;
        this.aiPlayerService = aiPlayerService;
        this.playerContextService = playerContextService;
        this.gameLockService = gameLockService;
        this.taskScheduler = taskScheduler;
    }

    /**
     * Orchestrates turn initialization for game start.
     * <p>
     * Timeline:
     * 1. Start turn timer
     * 2. Publish GameSnapshot with START type
     * 3. Send NextTreasure notifications to all players
     * 4. Trigger AI if current player is AI-controlled
     * </p>
     * @param game the game that was started
     * @param nextTreasureEvents the NextTreasureAssignedEvents to send
     */
    public void orchestrateGameStart(Game game, List<NextTreasureAssignedEvent> nextTreasureEvents) {
        gameLockService.executeWithLock(() -> {
            String currentPlayerId = game.getCurrentPlayer().getId();

            log.info("Orchestrating game start turn initialization: gameId={}, currentPlayer={}",
                    game.getId(), currentPlayerId);

            timerService.startTurnTimer(currentPlayerId);
            log.debug("Turn timer started for game start");

            applicationEventPublisher.publish(new GameSnapshot(game, GameSnapshot.Type.START));
            log.debug("GameSnapshot START published");

            sendNextTreasureNotifications(nextTreasureEvents);

            scheduleAiExecutionIfNeeded(currentPlayerId);
        });
    }

    /**
     * Orchestrates turn initialization for turn advance.
     * <p>
     * Timeline:
     * 1. Start turn timer
     * 2. Publish GameSnapshot with UPDATE type
     * 3. Send NextTreasure notifications (if any)
     * 4. Trigger AI if current player is AI-controlled
     * </p>
     * @param game the game after turn advance
     * @param nextTreasureEvents the NextTreasureAssignedEvents to send (may be empty)
     */
    public void orchestrateTurnAdvance(Game game, List<NextTreasureAssignedEvent> nextTreasureEvents) {
        gameLockService.executeWithLock(() -> {
            String currentPlayerId = game.getCurrentPlayer().getId();

            log.info("Orchestrating turn advance initialization: gameId={}, currentPlayer={}",
                    game.getId(), currentPlayerId);

            timerService.startTurnTimer(currentPlayerId);
            log.debug("Turn timer started for turn advance");

            applicationEventPublisher.publish(new GameSnapshot(game, GameSnapshot.Type.UPDATE));
            log.debug("GameSnapshot UPDATE published");

            sendNextTreasureNotifications(nextTreasureEvents);

            scheduleAiExecutionIfNeeded(currentPlayerId);
        });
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

    /**
     * Schedules AI execution if the current player is AI-controlled and not connected.
     *
     * @param playerId the current player ID
     */
    private void scheduleAiExecutionIfNeeded(String playerId) {
        if (playerContextService.isAiControlled(playerId) && !playerContextService.isConnected(playerId)) {
            log.debug("Player is AI-controlled and not connected, scheduling AI turn: playerId={}", playerId);
            taskScheduler.schedule(
                () -> {
                    Game currentGame = gameRepository.getGame();
                    if (currentGame != null) {
                        aiPlayerService.executeFullTurn(currentGame, playerId);
                    }
                },
                Instant.now().plusMillis(10)
            );
        }
    }
}
