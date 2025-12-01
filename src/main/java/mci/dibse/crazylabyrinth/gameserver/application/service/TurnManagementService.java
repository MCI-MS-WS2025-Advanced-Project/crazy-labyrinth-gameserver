package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepository;
import mci.dibse.crazylabyrinth.gameserver.shared.model.Treasure;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/**
 * Application service responsible for managing turn flow and game completion.
 * Handles turn advancement, game finish logic, and winner determination.
 */
@Service
public class TurnManagementService {

    private final GameRepository gameRepository;
    private final GameTimerService timerService;
    private final NotificationService notificationService;
    private final AiDecisionService aiService;
    private final PlayerActionService playerActionService;
    private final mci.dibse.crazylabyrinth.gameserver.application.event.DomainEventPublisher eventPublisher;
    private final GameStateDTOMapper dtoMapper;

    /**
     * Constructs a TurnManagementService with required dependencies.
     */
    public TurnManagementService(
            GameRepository gameRepository,
            GameTimerService timerService,
            NotificationService notificationService,
            AiDecisionService aiService,
            PlayerActionService playerActionService,
            mci.dibse.crazylabyrinth.gameserver.application.event.DomainEventPublisher eventPublisher,
            GameStateDTOMapper dtoMapper) {
        this.gameRepository = gameRepository;
        this.timerService = timerService;
        this.notificationService = notificationService;
        this.aiService = aiService;
        this.playerActionService = playerActionService;
        this.eventPublisher = eventPublisher;
        this.dtoMapper = dtoMapper;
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

        notificationService.notifyPlayerTurn(
                dtoMapper.mapToPlayerTurnDTO(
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
        // Notify about next treasure if one was found
        if (nextTreasure != null) {
            notificationService.sendNextTreasure(game.getCurrentPlayer().getId(), nextTreasure);
        }

        // Check win condition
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
        notificationService.notifyGameOver(
                dtoMapper.mapToGameOverDTO(winner, List.of())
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

