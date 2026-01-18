package mci.dibse.crazylabyrinth.gameserver.application.usecase.game;

import mci.dibse.crazylabyrinth.gameserver.application.event.GameOverNotificationEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerGameStats;
import mci.dibse.crazylabyrinth.gameserver.application.model.RankingEntry;
import mci.dibse.crazylabyrinth.gameserver.application.service.AchievementService;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameLockService;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerContextService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Handles the finalization of a game, including achievement evaluation and client notification.
 */
@Service
public class GameFinishedUseCase {

    private static final Logger log = LoggerFactory.getLogger(GameFinishedUseCase.class);

    private final ApplicationEventPublisher applicationEventPublisher;
    private final PlayerContextService playerContextService;
    private final AchievementService achievementService;
    private final GameLockService gameLockService;

    /**
     * Constructs the use case with required dependencies.
     *
     * @param applicationEventPublisher Event publisher for notifying clients.
     * @param playerContextService Service for managing player context.
     * @param achievementService Service for evaluating achievements.
     * @param gameLockService Service for game-level locking to prevent race conditions.
     */
    public GameFinishedUseCase(
            ApplicationEventPublisher applicationEventPublisher,
            PlayerContextService playerContextService,
            AchievementService achievementService,
            GameLockService gameLockService) {
        this.applicationEventPublisher = applicationEventPublisher;
        this.playerContextService = playerContextService;
        this.achievementService = achievementService;
        this.gameLockService = gameLockService;
    }

    /**
     * Finalizes the game by evaluating achievements, calculating rankings, and notifying clients.
     * <p>
     * Wrapped with game-level lock to prevent race conditions.
     * </p>
     * @param game The finished game.
     */
    public void execute(Game game) {
        log.info("Finalizing game: gameId={}", game.getId());

        gameLockService.executeWithLock(() -> {
            evaluateAchievements(game);

            String winnerId = game.getWinner() != null ? game.getWinner().getId() : null;
            log.info("Game finished: gameId={}, winnerId={}", game.getId(), winnerId);

            List<RankingEntry> rankings = createRankings(game);
            log.debug("Final rankings created for {} players", rankings.size());

            applicationEventPublisher.publish(new GameOverNotificationEvent(winnerId, rankings));
        });
    }

    /**
     * Evaluates achievements for all players based on their statistics.
     *
     * @param game The finished game.
     */
    private void evaluateAchievements(Game game) {
        Map<String, PlayerGameStats> allPlayerStats = new HashMap<>();
        for (Player player : game.getPlayers()) {
            PlayerGameStats stats = playerContextService.getStatistics(player.getId());
            allPlayerStats.put(player.getId(), stats);
        }
        achievementService.evaluateAndUnlockAchievements(allPlayerStats);
    }

    /**
     * Creates the final rankings for players based on their performance.
     *
     * @param game The finished game.
     * @return List of ranking entries with player statistics.
     */
    private List<RankingEntry> createRankings(Game game) {
        List<RankingEntry> rankings = new ArrayList<>();
        List<Player> sortedPlayers = game.getPlayers().stream()
                .sorted(Comparator
                        .comparingInt((Player p) -> p.getTreasuresFound().size()).reversed()
                        .thenComparingInt(p -> playerContextService.getStatistics(p.getId()).getStepsTaken()))
                .toList();
        Player winner = game.getWinner();
        int rank = 1;
        for (Player player : sortedPlayers) {
            PlayerGameStats stats = playerContextService.getStatistics(player.getId());
            int score = player.getTreasuresFound().size() * 100;
            if (winner != null && player.getId().equals(winner.getId())) {
                score += 100;
            }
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
