package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerGameStats;
import mci.dibse.crazylabyrinth.gameserver.application.port.ConnectionTimeoutPort;
import mci.dibse.crazylabyrinth.gameserver.application.port.TimerServicePort;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Service for managing application lifecycle transitions and state.
 */
@Service
public class ApplicationLifecycleService {

    private static final Logger log = LoggerFactory.getLogger(ApplicationLifecycleService.class);

    private final GameRepositoryPort gameRepository;
    private final TimerServicePort timerService;
    private final ConnectionTimeoutPort connectionTimeoutPort;
    private final PlayerContextService playerContextService;
    private final AchievementService achievementService;

    /**
     * Constructs the lifecycle coordinator with required dependencies.
     *
     * @param gameRepository Repository for game state.
     * @param timerService Service for managing timers.
     * @param connectionTimeoutPort Port for managing connection timeouts.
     * @param playerContextService Service for player context management.
     * @param achievementService Service for managing achievements.
     */
    public ApplicationLifecycleService(
            GameRepositoryPort gameRepository,
            TimerServicePort timerService,
            ConnectionTimeoutPort connectionTimeoutPort,
            PlayerContextService playerContextService,
            AchievementService achievementService) {
        this.gameRepository = gameRepository;
        this.timerService = timerService;
        this.connectionTimeoutPort = connectionTimeoutPort;
        this.playerContextService = playerContextService;
        this.achievementService = achievementService;
    }

    /**
     * Performs a complete reset of all application-layer state.
     */
    public void performCompleteReset() {
        log.info("Performing complete application reset");
        stopAllTimers();
        connectionTimeoutPort.clearAllTimeouts();
        clearGameState();
        playerContextService.resetAll();
        achievementService.resetAllAchievements();
        log.info("Complete application reset completed");
    }

    /**
     * Prepares the application for a new game by resetting game-specific state.
     */
    public void prepareForGameStart() {
        log.info("Preparing application for game start");
        playerContextService.prepareForNewGame();
        achievementService.resetAllAchievements();
        log.debug("Application prepared for new game");
    }

    /**
     * Prepares the application for returning to the lobby after a game ends.
     *
     * @param finishedGame The game that just completed.
     */
    public void prepareForLobbyReturn(Game finishedGame) {
        log.info("Preparing application for return to lobby");
        stopAllTimers();
        connectionTimeoutPort.clearAllTimeouts();
        evaluateEndGameAchievements();
        List<String> disconnectedPlayerIds = finishedGame.getPlayers().stream()
                .map(Player::getId)
                .filter(playerId -> !playerContextService.isConnected(playerId))
                .toList();
        playerContextService.prepareForLobbyReturn(disconnectedPlayerIds);
        achievementService.resetAllAchievements();
        log.info("Application prepared for lobby return");
    }

    /**
     * Handles cleanup when a player disconnects during gameplay.
     */
    public void handlePlayerDisconnect() {
        if (playerContextService.areAllPlayersDisconnected()) {
            log.info("All players disconnected - performing complete reset");
            performCompleteReset();
        } else {
            log.debug("Player disconnected but others remain connected");
        }
    }

    /**
     * Prepares the application for a new lobby session.
     */
    public void prepareForNewLobby() {
        log.info("Preparing for new lobby session");
        playerContextService.clearAllTokens();
        log.debug("New lobby session prepared");
    }

    /**
     * Evaluates and awards end-game achievements based on player statistics.
     */
    private void evaluateEndGameAchievements() {
        log.debug("Evaluating end-game achievements");
        Map<String, PlayerGameStats> allPlayerStats = playerContextService.getAllStatistics();
        achievementService.evaluateAndUnlockAchievements(allPlayerStats);
    }

    /**
     * Stops all active timers.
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
        log.debug("Clearing game state from repository");
        gameRepository.clear();
    }
}
