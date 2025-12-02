package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.event.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.GameOverNotificationEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.NextTreasureAssignedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerTurnStartedEvent;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepository;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Treasure;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/**
 * Application service responsible for managing turn flow and game completion.
 * Handles turn advancement, game finish logic, and winner determination.
 * Uses event-driven architecture - publishes events instead of calling NotificationService.
 */
@Service
public class TurnManagementService {

    private final GameRepository gameRepository;
    private final GameTimerService timerService;
    private final AiDecisionService aiService;
    private final mci.dibse.crazylabyrinth.gameserver.application.event.DomainEventPublisher eventPublisher;
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * Constructs a TurnManagementService with required dependencies.
     */
    public TurnManagementService(
            GameRepository gameRepository,
            GameTimerService timerService,
            AiDecisionService aiService,
            mci.dibse.crazylabyrinth.gameserver.application.event.DomainEventPublisher eventPublisher,
            ApplicationEventPublisher applicationEventPublisher) {
        this.gameRepository = gameRepository;
        this.timerService = timerService;
        this.aiService = aiService;
        this.eventPublisher = eventPublisher;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    /**
     * Advances the game to the next player's turn.
     * Resets timers and triggers AI turn if the next player is AI-controlled.
     * @param game the current game instance
     */
    public void advanceTurn(Game game) {
        game.nextTurn();
        timerService.startTurnTimer(game.getCurrentPlayer().getId());
        gameRepository.save(game);
        eventPublisher.publishEventsFrom(game);

        // Publish player turn started event (includes timer context not available in domain event)
        applicationEventPublisher.publish(
                new PlayerTurnStartedEvent(
                        game.getCurrentPlayer(),
                        game.getBoard().getSpareTile(),
                        timerService.getTotalTurnTimeSeconds()
                )
        );

        if (game.getCurrentPlayer().isAiControlled()) {
            aiService.calculateFullTurn(game);
        }
    }

    /**
     * Handles move completion - either advances turn or finishes game if player won.
     * @param game the current game instance
     * @param nextTreasure the next treasure target, if any
     */
    public void handleMoveCompletion(Game game, Treasure nextTreasure) {
        if (nextTreasure != null) {
            applicationEventPublisher.publish(
                    new NextTreasureAssignedEvent(game.getCurrentPlayer().getId(), nextTreasure)
            );
        }

        if (game.hasCurrentPlayerWon()) {
            finishGame(game, game.getCurrentPlayer());
        } else {
            advanceTurn(game);
        }
    }

    /**
     * Finishes the game with the specified winner.
     * Stops all timers and notifies clients.
     * @param game the current game instance
     * @param winner the winning player
     */
    public void finishGame(Game game, Player winner) {
        game.finish(winner);
        timerService.stopGameTimer();
        timerService.stopTurnTimer();
        gameRepository.save(game);
        eventPublisher.publishEventsFrom(game);

        //TODO create ranking
        // Publish game over notification event (includes ranking calculated at application layer)
        applicationEventPublisher.publish(
                new GameOverNotificationEvent(winner, List.of())
        );
    }

    /**
     * Handles game time expiration.
     * Determines the winner based on treasures found and finishes the game.
     */
    public void handleGameTimeExpired() {
        Game game = gameRepository.getGame();

        if (game == null || game.getStatus() != GameStatus.IN_PROGRESS) {
            return;
        }

        Player winner = game.getPlayers().stream()
                .max(Comparator.comparingInt(p -> p.getTreasuresFound().size()))
                .orElse(null);

        finishGame(game, winner);
    }
}

