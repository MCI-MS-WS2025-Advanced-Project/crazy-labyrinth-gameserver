package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.event.GameOverNotificationEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerGameStats;
import mci.dibse.crazylabyrinth.gameserver.application.model.RankingEntry;
import mci.dibse.crazylabyrinth.gameserver.application.port.TimerServicePort;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Handles the finalization of games, including stopping timers and publishing notifications.
 */
@Service
public class GameFinalizationService {

    private final GameRepositoryPort gameRepository;
    private final TimerServicePort timerService;
    private final TurnOrchestrationService turnOrchestrationService;
    private final DomainEventPublisher domainEventPublisher;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final PlayerStatisticsService playerStatisticsService;

    public GameFinalizationService(
            GameRepositoryPort gameRepository,
            TimerServicePort timerService,
            TurnOrchestrationService turnOrchestrationService,
            DomainEventPublisher domainEventPublisher,
            ApplicationEventPublisher applicationEventPublisher,
            PlayerStatisticsService playerStatisticsService) {
        this.gameRepository = gameRepository;
        this.timerService = timerService;
        this.turnOrchestrationService = turnOrchestrationService;
        this.domainEventPublisher = domainEventPublisher;
        this.applicationEventPublisher = applicationEventPublisher;
        this.playerStatisticsService = playerStatisticsService;
    }

    /**
     * Finalizes the game by stopping timers and notifying clients.
     *
     * @param game the game to finalize
     */
    public void onGameFinished(Game game) {
        stopAllTimers();
        notifyGameOver(game);
    }

    /**
     * Handles the expiration of the game timer by finishing the game early.
     */
    public void onGameTimerExpired() {
        Game game = gameRepository.getGame();

        if (game == null || game.getStatus() != GameStatus.IN_PROGRESS) {
            return;
        }

        game.finishGameEarly();
        gameRepository.save(game);
        domainEventPublisher.publishEventsFrom(game);
    }

    private void stopAllTimers() {
        timerService.stopGameTimer();
        turnOrchestrationService.stopTurnTimer();
    }

    private void notifyGameOver(Game game) {
        String winnerId = game.getWinner() != null ? game.getWinner().getId() : null;
        List<RankingEntry> rankings = createRankings(game);
        applicationEventPublisher.publish(new GameOverNotificationEvent(winnerId, rankings));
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
