package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerControlStrategyChangedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerControlStrategy;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerDisconnectedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.port.ConnectionServicePort;
import mci.dibse.crazylabyrinth.gameserver.application.port.TimerServicePort;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.TurnState;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Application service responsible for handling player disconnections, timeouts, and AI control.
 * Coordinates with AI service and manages game state when players become unavailable.
 * <p>
 * Delegates AI turn execution to AIPlayerService following proper architectural layering.
 * </p>
 * <p>
 * Uses domain events for notifications following DDD principles - does not depend on NotificationService directly.
 * Domain events are published and handled by DomainEventHandler which triggers appropriate notifications.
 * </p>
 */
@Service
public class PlayerConnectionService {

    private final GameRepositoryPort gameRepository;
    private final TimerServicePort timerService;
    private final ConnectionServicePort connectionService;
    private final AIPlayerService aiPlayerService;
    private final PlayerSessionService playerSessionService;
    private final DomainEventPublisher domainEventPublisher;
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * Constructs a PlayerConnectionService with required dependencies.
     */
    public PlayerConnectionService(
            GameRepositoryPort gameRepository,
            TimerServicePort timerService,
            ConnectionServicePort connectionService,
            AIPlayerService aiPlayerService,
            PlayerSessionService playerSessionService,
            DomainEventPublisher domainEventPublisher,
            ApplicationEventPublisher applicationEventPublisher) {
        this.gameRepository = gameRepository;
        this.timerService = timerService;
        this.connectionService = connectionService;
        this.aiPlayerService = aiPlayerService;
        this.playerSessionService = playerSessionService;
        this.domainEventPublisher = domainEventPublisher;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    /**
     * Toggles AI control for a player and triggers AI turn if needed.
     * @param playerId ID of the player
     * @param enabled true to enable AI, false to disable
     */
    public void toggleAi(String playerId, boolean enabled) {
        Game game = gameRepository.getGame();
        if (game == null)
            return;

        PlayerControlStrategy strategy = enabled
                ?PlayerControlStrategy.AI
                : PlayerControlStrategy.HUMAN;

        playerSessionService.setControlStrategy(playerId, strategy);

        applicationEventPublisher.publish(new PlayerControlStrategyChangedEvent(playerId, strategy)
        );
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

        if (playerSessionService.isAiControlled(playerId)) {
            return;
        }

        playerSessionService.setControlStrategy(playerId, PlayerControlStrategy.AI);

        applicationEventPublisher.publish(new PlayerDisconnectedEvent(playerId));

        List<String> playerIds = game.getPlayers().stream()
                .map(Player::getId)
                .collect(Collectors.toList());

        if (playerSessionService.areAllAiControlled(playerIds)) {
            game.cancel("All players disconnected");
            timerService.stopTurnTimer();
            timerService.stopGameTimer();
            playerSessionService.resetSession();
            domainEventPublisher.publishEventsFrom(game);
            gameRepository.save(game);
            return;
        }

        gameRepository.save(game);

        if (game.isCurrentPlayer(playerId)) {
            timerService.stopTurnTimer();

            if (game.getTurnState() == TurnState.WAITING_FOR_PUSH) {
                aiPlayerService.executeFullTurn(game, playerId);
            } else {
                aiPlayerService.executeMove(game, playerId);
            }
        }
    }

    /**
     * Handles turn timeout for a player.
     * Called by ApplicationEventHandler in response to TurnTimerExpiredEvent.
     * Forces AI control, disconnects the player, and triggers AI actions if needed.
     * Cancels the game if AI has replaced all players.
     * @param playerId ID of the player whose turn timed out
     */
    public void handleTurnTimeout(String playerId) {
        Game game = gameRepository.getGame();

        if (game == null || game.getStatus() != GameStatus.IN_PROGRESS) {
            return;
        }

        if (!game.getCurrentPlayer().getId().equals(playerId)) {
            return;
        }

        connectionService.closeConnection(playerId, "Disconnected due to turn timeout.");
    }
}