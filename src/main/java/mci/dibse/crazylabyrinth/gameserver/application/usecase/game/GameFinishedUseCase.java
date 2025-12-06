package mci.dibse.crazylabyrinth.gameserver.application.usecase.game;

import mci.dibse.crazylabyrinth.gameserver.application.event.GameOverNotificationEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerGameStats;
import mci.dibse.crazylabyrinth.gameserver.application.model.RankingEntry;
import mci.dibse.crazylabyrinth.gameserver.application.port.TimerServicePort;
import mci.dibse.crazylabyrinth.gameserver.application.service.AchievementService;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerStatisticsService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Finalizes the game by stopping timers and notifying clients with final rankings.
 * This use case is triggered when a game reaches its natural conclusion (win condition met).
 */
@Service
public class GameFinishedUseCase {

    private final TimerServicePort timerService;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final PlayerStatisticsService playerStatisticsService;
    private final AchievementService achievementService;

    public GameFinishedUseCase(
            TimerServicePort timerService,
            ApplicationEventPublisher applicationEventPublisher,
            PlayerStatisticsService playerStatisticsService,
            AchievementService achievementService) {
        this.timerService = timerService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.playerStatisticsService = playerStatisticsService;
        this.achievementService = achievementService;
    }

    /**
     * Executes the game finished use case.
     * Stops all timers, evaluates achievements, calculates final rankings, notifies clients,
     * and returns players to the lobby.
     *
     * @param game the finished game
     */
    public void execute(Game game) {
        timerService.stopGameTimer();
        timerService.stopTurnTimer();

        evaluateAchievements(game);

        String winnerId = game.getWinner() != null ? game.getWinner().getId() : null;
        List<RankingEntry> rankings = createRankings(game);
        applicationEventPublisher.publish(new GameOverNotificationEvent(winnerId, rankings));
    }

    /**
     * Evaluates and unlocks achievements for all players based on their statistics.
     *
     * @param game the finished game
     */
    private void evaluateAchievements(Game game) {
        Map<String, PlayerGameStats> allPlayerStats = new HashMap<>();

        for (Player player : game.getPlayers()) {
            PlayerGameStats stats = playerStatisticsService.getStatistics(player.getId());
            allPlayerStats.put(player.getId(), stats);
        }

        achievementService.evaluateAndUnlockAchievements(allPlayerStats);
    }

    /**
     * Creates the final rankings with player statistics.
     * Players are ranked by treasures collected (descending), then by steps taken (ascending).
     *
     * @param game the finished game
     * @return list of ranking entries with statistics
     */
    private List<RankingEntry> createRankings(Game game) {
        List<RankingEntry> rankings = new ArrayList<>();

        List<Player> sortedPlayers = game.getPlayers().stream()
                .sorted(Comparator
                        .comparingInt((Player p) -> p.getTreasuresFound().size()).reversed()
                        .thenComparingInt(p -> playerStatisticsService.getStatistics(p.getId()).getStepsTaken()))
                .toList();

        int rank = 1;
        for (Player player : sortedPlayers) {
            PlayerGameStats stats = playerStatisticsService.getStatistics(player.getId());

            int score = player.getTreasuresFound().size() * 100;

            RankingEntry entry = new RankingEntry(
                    player.getId(),
                    rank++,
                    score,
                    stats
            );
            rankings.add(entry);
        }

        return rankings;
    }
}

