package mci.dibse.crazylabyrinth.gameserver.application.usecase.lobby;

import mci.dibse.crazylabyrinth.gameserver.application.event.LobbyStateChangedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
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
 * Use case for disconnecting a player from the game lobby.
 * <p>
 * Removes the player from the lobby, reassigns admin role if necessary,
 * cleans up empty lobbies, and publishes events to notify remaining clients.
 * </p>
 */
@Service
public class DisconnectPlayerLobbyUseCase {

    private static final Logger log = LoggerFactory.getLogger(DisconnectPlayerLobbyUseCase.class);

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
     * Coordinator for application lifecycle transitions.
     */
    private final ApplicationLifecycleService lifecycleCoordinator;

    /**
     * Service for game-level locking to prevent race conditions.
     */
    private final GameLockService gameLockService;

    /**
     * Constructs a DisconnectPlayerUseCase with required dependencies.
     * @param gameRepository repository for game state
     * @param playerContextService unified service for player context
     * @param applicationEventPublisher event publisher
     * @param lifecycleCoordinator coordinator for lifecycle transitions
     * @param gameLockService service for game-level locking to prevent race conditions
     */
    public DisconnectPlayerLobbyUseCase(
            GameRepositoryPort gameRepository,
            PlayerContextService playerContextService,
            ApplicationEventPublisher applicationEventPublisher,
            ApplicationLifecycleService lifecycleCoordinator,
            GameLockService gameLockService) {
        this.gameRepository = gameRepository;
        this.playerContextService = playerContextService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.lifecycleCoordinator = lifecycleCoordinator;
        this.gameLockService = gameLockService;
    }

    /**
     * Executes the player disconnection use case.
     * <p>
     * Removes the player from the lobby, handles admin reassignment if necessary,
     * cleans up empty lobbies, and publishes updated lobby state to remaining players.
     * </p>
     * <p>
     * Wrapped with game-level lock to prevent race conditions.
     * </p>
     * @param playerId the ID of the player disconnecting
     */
    public void execute(String playerId) {
        log.debug("Executing DisconnectPlayerLobbyUseCase: playerId={}", playerId);

        gameLockService.executeWithLock(() -> {
            Game game = gameRepository.getGame();
            if (game == null || game.getStatus() != GameStatus.LOBBY) {
                log.debug("No active lobby found or game not in lobby state, skipping lobby disconnect");
                return;
            }

            boolean removed = game.removePlayer(playerId);

            if (removed) {
                log.info("Player removed from lobby: playerId={}, remainingPlayers={}",
                        playerId, game.getPlayerCount());

                playerContextService.unregisterPlayer(playerId);
                playerContextService.invalidateTokenForPlayer(playerId);

                lifecycleCoordinator.handlePlayerDisconnect();

                if (playerContextService.areAllPlayersDisconnected()){
                    log.info("All players disconnected from lobby");
                    return;
                }

                reassignAdminIfNeeded();
                publishUpdatedLobbyState(game);
            } else {
                log.debug("Player not found in lobby: playerId={}", playerId);
            }
        });
    }

    private void reassignAdminIfNeeded() {
        if (!playerContextService.hasAnyAdmin()) {
            playerContextService.promoteFirstToAdmin();
        }
    }

    private void publishUpdatedLobbyState(Game game) {
        applicationEventPublisher.publish(new LobbyStateChangedEvent(game.getPlayers()));
    }
}