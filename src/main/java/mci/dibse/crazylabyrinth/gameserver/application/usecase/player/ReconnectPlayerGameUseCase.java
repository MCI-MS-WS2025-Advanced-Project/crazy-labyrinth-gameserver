package mci.dibse.crazylabyrinth.gameserver.application.usecase.player;

import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerConnectedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerInfoChangedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerReconnectedToGameEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.exception.ApplicationException;
import mci.dibse.crazylabyrinth.gameserver.application.exception.PlayerNotFoundException;
import mci.dibse.crazylabyrinth.gameserver.application.model.enums.PlayerControlStrategy;
import mci.dibse.crazylabyrinth.gameserver.application.port.ConnectionTimeoutPort;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameLockService;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerContextService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Use case for reconnecting a player to a running game.
 * <p>
 * Validates the identifier token, ensures the game is in progress (not in lobby or finished),
 * verifies the player exists in the game, and marks the player as connected.
 * Tokens can only be used to reconnect to running games.
 * Cancels any pending reconnection timeout when the player successfully reconnects.
 * </p>
 */
@Service
public class ReconnectPlayerGameUseCase {

    private static final Logger log = LoggerFactory.getLogger(ReconnectPlayerGameUseCase.class);

    /**
     * Repository for persisting and retrieving game state.
     */
    private final GameRepositoryPort gameRepository;

    /**
     * Service for managing unified player context.
     */
    private final PlayerContextService playerContextService;

    /**
     * Event publisher for publishing application events.
     */
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * Port for managing connection timeouts.
     */
    private final ConnectionTimeoutPort connectionTimeoutPort;

    /**
     * Service for game-level locking to prevent race conditions.
     */
    private final GameLockService gameLockService;


    /**
     * Constructs a ReconnectPlayerUseCase with required dependencies.
     * @param gameRepository repository for game state
     * @param playerContextService unified service for player context
     * @param applicationEventPublisher event publisher for application events
     * @param connectionTimeoutPort port for managing connection timeouts
     * @param gameLockService service for game-level locking to prevent race conditions
     */
    public ReconnectPlayerGameUseCase(
            GameRepositoryPort gameRepository,
            PlayerContextService playerContextService,
            ApplicationEventPublisher applicationEventPublisher,
            ConnectionTimeoutPort connectionTimeoutPort,
            GameLockService gameLockService) {
        this.gameRepository = gameRepository;
        this.playerContextService = playerContextService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.connectionTimeoutPort = connectionTimeoutPort;
        this.gameLockService = gameLockService;
    }

    /**
     * Executes the player reconnection use case.
     * <p>
     * Validates the token, ensures the game is running (not in lobby or finished),
     * verifies the player exists in the game, marks them as connected, and publishes
     * events to notify other clients.
     * </p>
     * <p>
     * Wrapped with game-level lock to prevent race conditions.
     * </p>
     * @param identifierToken the identifier token for reconnection
     * @return the player ID associated with the token
     * @throws ApplicationException if validation fails
     */
    public String execute(String identifierToken) {
        log.debug("Attempting player reconnection with token");

        return gameLockService.executeWithLock(() -> {
            String playerId = playerContextService.getPlayerIdByToken(identifierToken);

            if (playerId == null) {
                log.warn("Reconnection failed: invalid or expired token");
                throw new PlayerNotFoundException(
                    "Invalid or expired reconnection token. Please connect as a new player.");
            }

            Game game = getGameOrThrow();

            if (game.getStatus() == GameStatus.LOBBY) {
                log.warn("Reconnection failed: no running game for playerId={}", playerId);
                throw new ApplicationException(
                    "Reconnection token can only be used for running games. Please connect as a new player.");
            }


            Player player = game.getPlayers().stream()
                .filter(p -> p.getId().equals(playerId))
                .findFirst()
                .orElse(null);

            if (player == null) {
                log.warn("Reconnection failed: player not found in game, playerId={}", playerId);
                throw new PlayerNotFoundException(
                    "Player not found in the current game. Token may be invalid.");
            }

            connectionTimeoutPort.cancelReconnectTimeout(playerId);

            playerContextService.setConnected(playerId, true);
            playerContextService.setControlStrategy(playerId, PlayerControlStrategy.HUMAN);

            publishReconnectionEvents(player, identifierToken);

            log.info("Player reconnected successfully: playerId={}, name={}",
                    playerId, player.getName());

            return playerId;
        });
    }

    private Game getGameOrThrow() {
        Game game = gameRepository.getGame();
        if (game == null) {
            throw new ApplicationException("Game not initialized.");
        }
        return game;
    }

    /**
     * Publishes events for player reconnection.
     * The ApplicationEventHandler will handle sending appropriate notifications.
     * @param player the player who reconnected
     * @param identifierToken the identifier token
     */
    private void publishReconnectionEvents(Player player, String identifierToken) {
        applicationEventPublisher.publish(new PlayerConnectedEvent(player.getId(), identifierToken));
        applicationEventPublisher.publish(new PlayerInfoChangedEvent(player));
        applicationEventPublisher.publish(new PlayerReconnectedToGameEvent(player.getId()));
    }
}