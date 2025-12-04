package mci.dibse.crazylabyrinth.gameserver.application.event.handler;

import mci.dibse.crazylabyrinth.gameserver.application.service.AchievementService;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerStatisticsService;
import mci.dibse.crazylabyrinth.gameserver.domain.event.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/**
 * Service that listens to domain events and tracks player statistics accordingly.
 * <p>
 * This service bridges the domain layer (which emits events about game actions) with
 * the application layer (which tracks statistics for features like achievements).
 * The domain layer remains unaware of statistics tracking.
 * </p>
 */
@Service
public class StatisticsEventHandler {

    private static final Logger log = LoggerFactory.getLogger(StatisticsEventHandler.class);

    private final PlayerStatisticsService playerStatisticsService;
    private final AchievementService achievementService;
    private final GameRepositoryPort gameRepository;

    public StatisticsEventHandler(
            PlayerStatisticsService playerStatisticsService,
            AchievementService achievementService,
            GameRepositoryPort gameRepository) {
        this.playerStatisticsService = playerStatisticsService;
        this.achievementService = achievementService;
        this.gameRepository = gameRepository;
    }

    /**
     * Handles GameStartedEvent by resetting statistics for a new game.
     * @param event the game started event
     */
    @EventListener
    public void handleGameStarted(GameStartedEvent event) {
        log.debug("Resetting statistics for new game: {}", event.getGameId());
        playerStatisticsService.resetAllStatistics();
        achievementService.resetAllAchievements();
    }

    /**
     * Handles BoardShiftedEvent by incrementing the tile push counter.
     * @param event the board shifted event
     */
    @EventListener
    public void handleBoardShifted(BoardShiftedEvent event) {
        log.debug("Player {} pushed a tile", event.getPlayerId());
        playerStatisticsService.incrementTilesPushed(event.getPlayerId());

        var game = gameRepository.getGame();
        if (game != null) {
            achievementService.checkAndUnlockAchievements(
                    event.getGameId(),
                    event.getPlayerId(),
                    playerStatisticsService.getStatistics(event.getPlayerId())
            );
        }
    }

    /**
     * Handles PlayerMovedEvent by incrementing the step counter if the player actually moved.
     * @param event the player moved event
     */
    @EventListener
    public void handlePlayerMoved(PlayerMovedEvent event) {
        Coordinates from = event.getFrom();
        Coordinates to = event.getTo();

        if (!from.equals(to)) {
            log.debug("Player {} took a step from {} to {}", event.getPlayerId(), from, to);
            playerStatisticsService.incrementSteps(event.getPlayerId());

            var game = gameRepository.getGame();
            if (game != null) {
                achievementService.checkAndUnlockAchievements(
                        event.getGameId(),
                        event.getPlayerId(),
                        playerStatisticsService.getStatistics(event.getPlayerId())
                );
            }
        }
    }

    /**
     * Handles TreasureCollectedEvent by incrementing the treasure counter.
     * @param event the treasure collected event
     */
    @EventListener
    public void handleTreasureCollected(TreasureCollectedEvent event) {
        log.debug("Player {} collected a treasure", event.getPlayerId());
        playerStatisticsService.incrementTreasuresCollected(event.getPlayerId());

        var game = gameRepository.getGame();
        if (game != null) {
            achievementService.checkAndUnlockAchievements(
                    event.getGameId(),
                    event.getPlayerId(),
                    playerStatisticsService.getStatistics(event.getPlayerId())
            );
        }
    }
}