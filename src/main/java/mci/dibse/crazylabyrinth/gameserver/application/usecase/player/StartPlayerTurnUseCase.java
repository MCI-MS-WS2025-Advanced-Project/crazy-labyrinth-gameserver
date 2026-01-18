package mci.dibse.crazylabyrinth.gameserver.application.usecase.player;

import mci.dibse.crazylabyrinth.gameserver.application.exception.ApplicationException;
import mci.dibse.crazylabyrinth.gameserver.application.port.TimerServicePort;
import mci.dibse.crazylabyrinth.gameserver.application.service.AIPlayerService;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameLockService;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerContextService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Starts a new player turn by setting up timers, sending notifications, and triggering AI if needed.
 * This use case is triggered when a turn begins (game start or turn advance).
 */
@Service
public class StartPlayerTurnUseCase {

    private static final Logger log = LoggerFactory.getLogger(StartPlayerTurnUseCase.class);

    /**
     * Repository for accessing and persisting game state.
     */
    private final GameRepositoryPort gameRepository;

    /**
     * Service for managing turn timers.
     */
    private final TimerServicePort timerService;

    /**
     * Service for executing AI player turns.
     */
    private final AIPlayerService aiPlayerService;

    /**
     * Unified service for player context (control strategy, connection status).
     */
    private final PlayerContextService playerContextService;

    /**
     * Service for game-level locking to prevent race conditions.
     */
    private final GameLockService gameLockService;

    /**
     * Constructs a StartPlayerTurnUseCase with required dependencies.
     *
     * @param gameRepository          repository for game state
     * @param timerService            service for managing turn timers
     * @param aiPlayerService         service for executing AI player turns
     * @param playerContextService    unified service for player context
     * @param gameLockService         service for game-level locking to prevent race conditions
     */
    public StartPlayerTurnUseCase(
            GameRepositoryPort gameRepository,
            TimerServicePort timerService,
            AIPlayerService aiPlayerService,
            PlayerContextService playerContextService,
            GameLockService gameLockService) {
        this.gameRepository = gameRepository;
        this.timerService = timerService;
        this.aiPlayerService = aiPlayerService;
        this.playerContextService = playerContextService;
        this.gameLockService = gameLockService;
    }

    /**
     * Executes the start player turn use case.
     * Sets up turn infrastructure (timer, notifications) and triggers AI if applicable.
     * <p>
     * Wrapped with game-level lock to prevent race conditions.
     * </p>
     * @param playerId the unique identifier of the player whose turn is starting
     */
    public void execute(String playerId) {
        gameLockService.executeWithLock(() -> {
            Game game = getGameOrThrow();

            log.info("Starting player turn: playerId={}", playerId);

            timerService.startTurnTimer(playerId);

            if (playerContextService.isAiControlled(playerId) && !playerContextService.isConnected(playerId)) {
                log.debug("Player is AI-controlled and not connected, executing AI turn: playerId={}", playerId);
                aiPlayerService.executeFullTurn(game, playerId);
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

