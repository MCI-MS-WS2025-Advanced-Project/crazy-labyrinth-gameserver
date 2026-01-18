package mci.dibse.crazylabyrinth.gameserver.application.usecase.player;

import mci.dibse.crazylabyrinth.gameserver.application.port.ConnectionServicePort;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameLockService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Use case for handling player turn timeout.
 * <p>
 * Disconnects a player when their turn time expires, triggering AI takeover
 * or other disconnection handling logic.
 * </p>
 */
@Service
public class PlayerTurnTimedOutUseCase {

    private static final Logger log = LoggerFactory.getLogger(PlayerTurnTimedOutUseCase.class);

    /**
     * Repository for persisting and retrieving game state.
     */
    private final GameRepositoryPort gameRepository;

    /**
     * Port for closing WebSocket connections.
     */
    private final ConnectionServicePort connectionService;

    /**
     * Service for game-level locking to prevent race conditions.
     */
    private final GameLockService gameLockService;

    /**
     * Constructs a HandlePlayerTimeoutUseCase with required dependencies.
     * @param gameRepository repository for game state
     * @param connectionService port for connection management
     * @param gameLockService service for game-level locking to prevent race conditions
     */
    public PlayerTurnTimedOutUseCase(
            GameRepositoryPort gameRepository,
            ConnectionServicePort connectionService,
            GameLockService gameLockService) {
        this.gameRepository = gameRepository;
        this.connectionService = connectionService;
        this.gameLockService = gameLockService;
    }

    /**
     * Executes the turn timeout use case.
     * <p>
     * Validates that the game is in progress and the specified player is the current player,
     * then closes their WebSocket connection with a timeout message.
     * This triggers HandlePlayerDisconnectionUseCase which switches them to AI control.
     * </p>
     * <p>
     * Wrapped with game-level lock to prevent race conditions.
     * </p>
     * @param playerId the ID of the player whose turn timed out
     */
    public void execute(String playerId) {
        log.debug("Processing turn timeout for player: playerId={}", playerId);

        gameLockService.executeWithLock(() -> {
            Game game = gameRepository.getGame();

            if (game == null || game.getStatus() != GameStatus.IN_PROGRESS) {
                log.debug("No active game or game not in progress, ignoring timeout");
                return;
            }

            if (!game.getCurrentPlayer().getId().equals(playerId)) {
                log.debug("Player is no longer current player, ignoring timeout: playerId={}", playerId);
                return;
            }

            log.info("Player turn timed out, disconnecting: playerId={}", playerId);
            connectionService.closeConnection(playerId, "Disconnected due to turn timeout.");
        });
    }
}
