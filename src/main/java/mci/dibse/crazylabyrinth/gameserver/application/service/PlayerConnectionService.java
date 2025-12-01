package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.event.GameTimerExpiredEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.TurnTimedOutEvent;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepository;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.TurnState;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/**
 * Application service responsible for handling player disconnections, timeouts, and AI control.
 * Coordinates with AI service and manages game state when players become unavailable.
 */
@Service
public class PlayerConnectionService {

    private final GameRepository gameRepository;
    private final GameTimerService timerService;
    private final NotificationService notificationService;
    private final ConnectionService connectionService;
    private final AiDecisionService aiService;
    private final TurnManagementService turnManagementService;

    /**
     * Constructs a PlayerConnectionService with required dependencies.
     */
    public PlayerConnectionService(
            GameRepository gameRepository,
            GameTimerService timerService,
            NotificationService notificationService,
            ConnectionService connectionService,
            AiDecisionService aiService,
            TurnManagementService turnManagementService) {
        this.gameRepository = gameRepository;
        this.timerService = timerService;
        this.notificationService = notificationService;
        this.connectionService = connectionService;
        this.aiService = aiService;
        this.turnManagementService = turnManagementService;
    }

    /**
     * Toggles AI control for a player and triggers AI turn if needed.
     * @param playerId ID of the player
     * @param enabled true to enable AI, false to disable
     */
    public void toggleAi(String playerId, boolean enabled) {
        Game game = gameRepository.getGame();
        if (game == null) return;

        Player player = game.getPlayer(playerId);
        player.setAiControlled(enabled);

        notificationService.notifyGameStateUpdate(game);

        if (game.getStatus() == GameStatus.IN_PROGRESS && enabled && game.isCurrentPlayer(playerId)) {
            aiService.performFullTurn(game);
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

        player.setAiControlled(true);
        notificationService.notifyPlayerDisconnected(playerId);

        // Check if all players are now AI-controlled
        if (game.areAllPlayersAiControlled()) {
            game.finish(null);
            timerService.stopTurnTimer();
            timerService.stopGameTimer();
            gameRepository.save(game);
            return;
        }

        // If it's this player's turn, let AI take over
        if (game.isCurrentPlayer(playerId)) {
            timerService.stopTurnTimer();

            if (game.getTurnState() == TurnState.WAITING_FOR_PUSH) {
                aiService.performFullTurn(game);
            } else {
                aiService.performMovePawn(game);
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

        Player player = game.getCurrentPlayer();
        player.setAiControlled(true);

        connectionService.closeConnection(playerId, "Disconnected due to turn timeout.");
        notificationService.notifyPlayerDisconnected(playerId);

        // Check if all players are now AI-controlled
        if (game.areAllPlayersAiControlled()) {
            game.finish(null);
            timerService.stopTurnTimer();
            timerService.stopGameTimer();
            gameRepository.save(game);
            return;
        }

        // Let AI complete the turn
        if (game.getTurnState() == TurnState.WAITING_FOR_PUSH) {
            aiService.performFullTurn(game);
        } else if (game.getTurnState() == TurnState.WAITING_FOR_MOVE) {
            aiService.performMovePawn(game);
        }
    }
}

