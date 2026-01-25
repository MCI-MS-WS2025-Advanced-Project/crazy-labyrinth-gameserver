package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.event.AchievementUnlockedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.GameSnapshot;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerGameStats;
import mci.dibse.crazylabyrinth.gameserver.application.model.RankingEntry;
import mci.dibse.crazylabyrinth.gameserver.application.port.NotificationServicePort;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.lobby.ReturnToLobbyUseCase;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Orchestrates the game end sequence ensuring proper event ordering.
 * <p>
 * This orchestrator ensures the following timeline:
 * 1. GameStateUpdate broadcasted (final game state)
 * 2. GameOver event broadcasted (winner and rankings)
 * 3. Achievement unlocks broadcasted (all achievements)
 * 4. LobbyState event broadcasted (return to lobby)
 * </p>
 * <p>
 * This ensures clients receive events in the correct order and return to lobby
 * only happens after all game-related notifications have been sent.
 * </p>
 */
@Service
public class GameEndOrchestrationService {

    private static final Logger log = LoggerFactory.getLogger(GameEndOrchestrationService.class);

    private final NotificationServicePort notificationService;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final PlayerContextService playerContextService;
    private final AchievementService achievementService;
    private final ReturnToLobbyUseCase returnToLobbyUseCase;
    private final GameLockService gameLockService;

    /**
     * Constructs the orchestrator with required dependencies.
     *
     * @param notificationService service for sending notifications to clients
     * @param applicationEventPublisher publisher for application events
     * @param playerContextService service for managing player context
     * @param achievementService service for evaluating achievements
     * @param returnToLobbyUseCase use case for returning players to lobby
     * @param gameLockService service for game-level locking
     */
    public GameEndOrchestrationService(
            NotificationServicePort notificationService,
            ApplicationEventPublisher applicationEventPublisher,
            PlayerContextService playerContextService,
            AchievementService achievementService,
            ReturnToLobbyUseCase returnToLobbyUseCase,
            GameLockService gameLockService) {
        this.notificationService = notificationService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.playerContextService = playerContextService;
        this.achievementService = achievementService;
        this.returnToLobbyUseCase = returnToLobbyUseCase;
        this.gameLockService = gameLockService;
    }

    /**
     * Orchestrates the complete game end sequence.
     * <p>
     * Timeline:
     * 1. Broadcast GameStateUpdate (final game state)
     * 2. Broadcast GameOver event (winner and rankings)
     * 3. Evaluate and broadcast Achievement unlocks
     * 4. Return to lobby (broadcasts LobbyState event)
     * </p>
     * @param game the finished game
     */
    public void orchestrateGameEnd(Game game) {
        gameLockService.executeWithLock(() -> {
            log.info("Orchestrating game end sequence: gameId={}", game.getId());

            applicationEventPublisher.publish(new GameSnapshot(game, GameSnapshot.Type.UPDATE));
            log.debug("Final GameStateUpdate broadcasted");

            String winnerId = game.getWinner() != null ? game.getWinner().getId() : null;
            List<RankingEntry> rankings = createRankings(game);
            notificationService.notifyGameOver(winnerId, rankings);
            log.info("GameOver broadcasted: gameId={}, winnerId={}", game.getId(), winnerId);

            List<AchievementUnlockedEvent> achievementEvents = evaluateAchievements(game);
            for (AchievementUnlockedEvent event : achievementEvents) {
                notificationService.notifyAchievementUnlocked(event.getPlayerId(), event.getAchievementType());
                log.debug("Achievement unlocked broadcasted: {} for player {}",
                        event.getAchievementType(), event.getPlayerId());
            }
            log.debug("All {} achievement unlocks broadcasted", achievementEvents.size());

            returnToLobbyUseCase.execute(game);
            log.info("Game end sequence completed, returned to lobby: gameId={}", game.getId());
        });
    }

    /**
     * Evaluates achievements for all players based on their statistics.
     *
     * @param game the finished game
     * @return list of achievement unlocked events
     */
    private List<AchievementUnlockedEvent> evaluateAchievements(Game game) {
        Map<String, PlayerGameStats> allPlayerStats = new HashMap<>();
        for (Player player : game.getPlayers()) {
            PlayerGameStats stats = playerContextService.getStatistics(player.getId());
            allPlayerStats.put(player.getId(), stats);
        }

        return achievementService.evaluateAndUnlockAchievements(allPlayerStats);
    }

    /**
     * Creates the final rankings for players based on their performance.
     *
     * @param game the finished game
     * @return list of ranking entries with player statistics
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
