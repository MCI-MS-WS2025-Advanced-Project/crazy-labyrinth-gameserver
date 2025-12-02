package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.dto.message.command.MovePawnCommand;
import mci.dibse.crazylabyrinth.gameserver.application.dto.message.command.PushTileCommand;
import mci.dibse.crazylabyrinth.gameserver.application.event.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.GameTimerExpiredEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.TurnTimedOutEvent;
import mci.dibse.crazylabyrinth.gameserver.domain.model.AiDecision;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.TurnState;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepository;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.Direction;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Application service responsible for handling player disconnections, timeouts, and AI control.
 * Coordinates with AI service and manages game state when players become unavailable.
 * <p>
 * Executes AI decisions by converting them to commands and using PlayerActionService.
 * Addresses Issue #21: AI Service Interface Violates Dependency Inversion
 * </p>
 * <p>
 * Uses domain events for notifications following DDD principles - does not depend on NotificationService directly.
 * Domain events are published and handled by DomainEventHandler which triggers appropriate notifications.
 * </p>
 */
@Service
public class PlayerConnectionService {

    private final GameRepository gameRepository;
    private final GameTimerService timerService;
    private final ConnectionService connectionService;
    private final AiDecisionService aiService;
    private final TurnManagementService turnManagementService;
    private final PlayerActionService playerActionService;
    private final DomainEventPublisher eventPublisher;

    /**
     * Constructs a PlayerConnectionService with required dependencies.
     */
    public PlayerConnectionService(
            GameRepository gameRepository,
            GameTimerService timerService,
            ConnectionService connectionService,
            AiDecisionService aiService,
            TurnManagementService turnManagementService,
            PlayerActionService playerActionService,
            DomainEventPublisher eventPublisher) {
        this.gameRepository = gameRepository;
        this.timerService = timerService;
        this.connectionService = connectionService;
        this.aiService = aiService;
        this.turnManagementService = turnManagementService;
        this.playerActionService = playerActionService;
        this.eventPublisher = eventPublisher;
    }

    /**
     * Toggles AI control for a player and triggers AI turn if needed.
     * @param playerId ID of the player
     * @param enabled true to enable AI, false to disable
     */
    public void toggleAi(String playerId, boolean enabled) {
        Game game = gameRepository.getGame();
        if (game == null) return;

        game.toggleAiControl(playerId, enabled);
        eventPublisher.publishEventsFrom(game);
        gameRepository.save(game);

        if (game.getStatus() == GameStatus.IN_PROGRESS && enabled && game.isCurrentPlayer(playerId)) {
            executeAiFullTurn(game, playerId);
        }
    }

    /**
     * Handles player disconnection during the game.
     * Forces AI control and triggers AI actions if needed.
     * Cancels the game if AI has replaced all players.
     * @param playerId ID of the disconnected player
     */
    public void handlePlayerDisconnect(String playerId) {
        Game game = gameRepository.getGame();

        if (game == null || game.getStatus() != GameStatus.IN_PROGRESS) {
            return;
        }

        Player player = game.getPlayer(playerId);

        if (player.isAiControlled()) {
            return;
        }

        game.toggleAiControl(playerId, true);
        eventPublisher.publishEventsFrom(game);

        // Check if all players are now AI-controlled
        if (game.areAllPlayersAiControlled()) {
            game.cancel();
            timerService.stopTurnTimer();
            timerService.stopGameTimer();
            eventPublisher.publishEventsFrom(game);
            gameRepository.save(game);
            return;
        }

        gameRepository.save(game);

        // If it's this player's turn, let AI take over
        if (game.isCurrentPlayer(playerId)) {
            timerService.stopTurnTimer();

            if (game.getTurnState() == TurnState.WAITING_FOR_PUSH) {
                executeAiFullTurn(game, playerId);
            } else {
                executeAiMove(game, playerId);
            }
        }
    }

    /**
     * Event listener for turn timeout events.
     * @param event TurnTimedOutEvent containing player ID
     */
    @EventListener
    public void onTurnTimeout(TurnTimedOutEvent event) {
        handlePlayerTurnTimeout(event.getPlayerId());
    }

    /**
     * Event listener for game timer expiration events.
     * @param event GameTimerExpiredEvent
     */
    @EventListener
    public void onGameTimerExpired(GameTimerExpiredEvent event) {
        turnManagementService.handleGameTimeExpired();
    }

    /**
     * Handles turn timeout for a player.
     * Forces AI control, disconnects the player, and triggers AI actions if needed.
     * Cancels the game if AI has replaced all players.
     * @param playerId ID of the player whose turn timed out
     */
    private void handlePlayerTurnTimeout(String playerId) {
        Game game = gameRepository.getGame();

        if (game == null || game.getStatus() != GameStatus.IN_PROGRESS) {
            return;
        }

        if (!game.getCurrentPlayer().getId().equals(playerId)) {
            return;
        }

        connectionService.closeConnection(playerId, "Disconnected due to turn timeout.");

        game.toggleAiControl(playerId, true);
        eventPublisher.publishEventsFrom(game);

        // Check if all players are now AI-controlled
        if (game.areAllPlayersAiControlled()) {
            game.cancel();
            timerService.stopTurnTimer();
            timerService.stopGameTimer();
            eventPublisher.publishEventsFrom(game);
            gameRepository.save(game);
            return;
        }

        gameRepository.save(game);

        // Let AI complete the turn
        if (game.getTurnState() == TurnState.WAITING_FOR_PUSH) {
            executeAiFullTurn(game, playerId);
        } else if (game.getTurnState() == TurnState.WAITING_FOR_MOVE) {
            executeAiMove(game, playerId);
        }
    }

    /**
     * Executes a full AI turn (push + move) by calculating decision and converting to commands.
     * @param game the current game state
     * @param playerId the AI player's ID
     */
    private void executeAiFullTurn(Game game, String playerId) {
        AiDecision decision = aiService.calculateFullTurn(game);

        if (decision.isFullTurn()) {
            // Execute push
            AiDecision.PushDecision pushDecision = decision.getPushDecision();
            List<Direction> entrances = calculateTileEntrances(pushDecision.getRotations());
            PushTileCommand pushCmd = new PushTileCommand(
                    pushDecision.getPushIndex(),
                    pushDecision.getPushDirection(),
                    entrances
            );
            playerActionService.pushTile(playerId, pushCmd);

            // Execute move
            AiDecision.MoveDecision moveDecision = decision.getMoveDecision();
            MovePawnCommand moveCmd = new MovePawnCommand(moveDecision.getTarget());
            playerActionService.movePawn(playerId, moveCmd);
        }
    }

    /**
     * Executes an AI move (move only) by calculating decision and converting to command.
     * @param game the current game state
     * @param playerId the AI player's ID
     */
    private void executeAiMove(Game game, String playerId) {
        AiDecision decision = aiService.calculateMove(game);

        AiDecision.MoveDecision moveDecision = decision.getMoveDecision();
        MovePawnCommand moveCmd = new MovePawnCommand(moveDecision.getTarget());
        playerActionService.movePawn(playerId, moveCmd);
    }

    /**
     * Calculates tile entrances based on number of rotations.
     * This is a simplified version - in a real implementation, this would consider
     * the actual spare tile's current entrances and rotate them.
     * @param rotations number of 90-degree clockwise rotations
     * @return list of directions representing entrances after rotation
     */
    private List<Direction> calculateTileEntrances(int rotations) {
        // TODO: Get actual spare tile entrances and rotate them
        // For now, return a default orientation
        List<Direction> entrances = new ArrayList<>();
        entrances.add(Direction.UP);
        entrances.add(Direction.RIGHT);
        return entrances;
    }
}

