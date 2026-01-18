package mci.dibse.crazylabyrinth.gameserver.application.usecase.player;

import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerInfoChangedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.model.enums.PlayerControlStrategy;
import mci.dibse.crazylabyrinth.gameserver.application.port.ConnectionTimeoutPort;
import mci.dibse.crazylabyrinth.gameserver.application.service.AIPlayerService;
import mci.dibse.crazylabyrinth.gameserver.application.service.ApplicationLifecycleService;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameLockService;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerContextService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Use case for handling player disconnection during active gameplay.
 * <p>
 * Switches a disconnected player to AI control to keep the game running.
 * Starts a reconnection timeout window; if the player doesn't reconnect
 * within the timeout, their token is invalidated.
 * If all players disconnect, the game is cancelled and cleanup is performed.
 * </p>
 */
@Service
public class DisconnectPlayerGameUseCase {

    private static final Logger log = LoggerFactory.getLogger(DisconnectPlayerGameUseCase.class);

    /**
     * Repository for persisting and retrieving game state.
     */
    private final GameRepositoryPort gameRepository;

    /**
     * Service for managing unified player context.
     */
    private final PlayerContextService playerContextService;

    /**
     * Publisher for publishing application events.
     */
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * Coordinator for application lifecycle transitions.
     */
    private final ApplicationLifecycleService lifecycleCoordinator;

    /**
     * Service for managing AI player actions.
     */
    private final AIPlayerService aiPlayerService;

    /**
     * Port for managing connection timeouts (reconnection window).
     */
    private final ConnectionTimeoutPort connectionTimeoutPort;

    /**
     * Service for game-level locking to prevent race conditions.
     */
    private final GameLockService gameLockService;

    /**
     * Constructs a HandlePlayerDisconnectionUseCase with required dependencies.
     * @param gameRepository repository for game state
     * @param playerContextService unified service for player context
     * @param applicationEventPublisher publisher for application events
     * @param lifecycleCoordinator coordinator for lifecycle transitions
     * @param aiPlayerService service for managing AI player actions
     * @param connectionTimeoutPort port for managing connection timeouts
     * @param gameLockService service for game-level locking to prevent race conditions
     */
    public DisconnectPlayerGameUseCase(
            GameRepositoryPort gameRepository,
            PlayerContextService playerContextService,
            ApplicationEventPublisher applicationEventPublisher,
            ApplicationLifecycleService lifecycleCoordinator,
            AIPlayerService aiPlayerService,
            ConnectionTimeoutPort connectionTimeoutPort,
            GameLockService gameLockService) {
        this.gameRepository = gameRepository;
        this.playerContextService = playerContextService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.lifecycleCoordinator = lifecycleCoordinator;
        this.aiPlayerService = aiPlayerService;
        this.connectionTimeoutPort = connectionTimeoutPort;
        this.gameLockService = gameLockService;
    }

    /**
     * Executes the player disconnection use case during active gameplay.
     * <p>
     * Marks the player as disconnected, switches them to AI control,
     * and handles token management based on disconnect type:
     * - Intentional (DISCONNECT command): Token is invalidated immediately
     * - Unintentional (websocket disconnect): Reconnection timeout is started
     * </p>
     * <p>
     * Wrapped with game-level lock to prevent race conditions.
     * </p>
     * @param playerId the ID of the disconnected player
     * @param intentional true if player sent DISCONNECT command, false if websocket lost
     */
    public void execute(String playerId, boolean intentional) {
        log.debug("Handling player disconnect from game: playerId={}, intentional={}",
                playerId, intentional);

        gameLockService.executeWithLock(() -> {
            Game game = gameRepository.getGame();

            if (game == null || game.getStatus() != GameStatus.IN_PROGRESS) {
                log.debug("No active game in progress, skipping game disconnect handling");
                return;
            }

            if (!playerContextService.isConnected(playerId)) {
                log.debug("Player already disconnected, skipping: playerId={}", playerId);
                return;
            }

            log.info("Player disconnected from game: playerId={}, intentional={}, switching to AI",
                    playerId, intentional);

            playerContextService.setConnected(playerId, false);
            playerContextService.setControlStrategy(playerId, PlayerControlStrategy.AI);

            if (intentional) {
                log.debug("Invalidating token for intentional disconnect: playerId={}", playerId);
                playerContextService.invalidateTokenForPlayer(playerId);
            } else {
                log.debug("Starting reconnect timeout for unintentional disconnect: playerId={}", playerId);
                connectionTimeoutPort.startReconnectTimeout(playerId);
            }

            lifecycleCoordinator.handlePlayerDisconnect();

            if (playerContextService.areAllPlayersDisconnected()) {
                log.info("All players disconnected from game");
                return;
            }

            applicationEventPublisher.publish(new PlayerInfoChangedEvent(game.getPlayer(playerId)));

            if (game.getCurrentPlayer().getId().equals(playerId)) {
                log.info("Disconnected player was current player, executing AI turn immediately: playerId={}", playerId);
                executeAiTurnBasedOnTurnState(game, playerId);
            }
        });
    }

    /**
     * Executes the appropriate AI action based on the current turn state.
     * If waiting for push, executes a full turn (push + move).
     * If waiting for move, executes only the move action.
     *
     * @param game the current game state
     * @param playerId the ID of the player to execute AI for
     */
    private void executeAiTurnBasedOnTurnState(Game game, String playerId) {
        switch (game.getTurnState()) {
            case WAITING_FOR_PUSH:
                log.debug("Executing full AI turn (push + move) for disconnected player: playerId={}", playerId);
                aiPlayerService.executeFullTurn(game, playerId);
                break;
            case WAITING_FOR_MOVE:
                log.debug("Executing AI move only for disconnected player: playerId={}", playerId);
                aiPlayerService.executeMove(game, playerId);
                break;
            default:
                log.warn("Unexpected turn state, skipping AI execution: turnState={}", game.getTurnState());
        }
    }
}