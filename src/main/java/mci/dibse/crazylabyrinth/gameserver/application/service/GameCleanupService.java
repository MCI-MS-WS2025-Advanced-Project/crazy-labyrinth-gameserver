package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.port.TimerServicePort;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Service responsible for coordinating complete cleanup of application-layer state.
 */
@Service
public class GameCleanupService {

    private static final Logger log = LoggerFactory.getLogger(GameCleanupService.class);

    private final GameRepositoryPort gameRepository;
    private final TimerServicePort timerService;
    private final PlayerSessionService playerSessionService;
    private final PlayerStatisticsService playerStatisticsService;
    private final AchievementService achievementService;
    private final PlayerIdentifierTokenService tokenService;

    /**
     * Constructs a GameCleanupService with all stateful services that need cleanup.
     *
     * @param gameRepository repository for game state
     * @param timerService service for managing timers
     * @param playerSessionService service for managing player sessions
     * @param playerStatisticsService service for managing player statistics
     * @param achievementService service for managing achievements
     * @param tokenService service for managing player identifier tokens
     */
    public GameCleanupService(
            GameRepositoryPort gameRepository,
            TimerServicePort timerService,
            PlayerSessionService playerSessionService,
            PlayerStatisticsService playerStatisticsService,
            AchievementService achievementService,
            PlayerIdentifierTokenService tokenService) {
        this.gameRepository = gameRepository;
        this.timerService = timerService;
        this.playerSessionService = playerSessionService;
        this.playerStatisticsService = playerStatisticsService;
        this.achievementService = achievementService;
        this.tokenService = tokenService;
    }

    /**
     * Performs complete cleanup of all application-layer state.
     */
    public void performCompleteCleanup() {
        log.info("Performing complete application state cleanup");

        stopAllTimers();
        clearGameState();
        resetApplicationServices();

        log.info("Application state cleanup completed");
    }

    /**
     * Stops all active timers (turn timer and game timer).
     */
    private void stopAllTimers() {
        log.debug("Stopping all timers");
        timerService.stopTurnTimer();
        timerService.stopGameTimer();
    }

    /**
     * Clears the game state from the repository.
     */
    private void clearGameState() {
        log.debug("Clearing game state");
        gameRepository.clear();
    }

    /**
     * Resets all stateful application services to their initial state.
     */
    private void resetApplicationServices() {
        log.debug("Resetting application services");

        playerStatisticsService.resetAllStatistics();
        achievementService.resetAllAchievements();
        playerSessionService.clearAll();
        tokenService.clearAllTokens();
    }
}