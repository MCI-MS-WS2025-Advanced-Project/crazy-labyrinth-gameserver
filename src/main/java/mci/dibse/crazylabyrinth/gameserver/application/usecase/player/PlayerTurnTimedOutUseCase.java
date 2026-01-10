package mci.dibse.crazylabyrinth.gameserver.application.usecase.player;

import mci.dibse.crazylabyrinth.gameserver.application.port.ConnectionServicePort;
import mci.dibse.crazylabyrinth.gameserver.application.service.AIPlayerService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.TurnState;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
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

    /**
     * Repository for persisting and retrieving game state.
     */
    private final GameRepositoryPort gameRepository;

    /**
     * Port for closing WebSocket connections.
     */
    private final ConnectionServicePort connectionService;

    /**
     * Service for AI player control.
     */
    private final AIPlayerService aiPlayerService;
    /**
     * Constructs a HandlePlayerTimeoutUseCase with required dependencies.
     * @param gameRepository repository for game state
     * @param connectionService port for connection management
     */
    public PlayerTurnTimedOutUseCase(
            GameRepositoryPort gameRepository,
            ConnectionServicePort connectionService,
            AIPlayerService aiPlayerService) {
        this.gameRepository = gameRepository;
        this.connectionService = connectionService;
        this.aiPlayerService = aiPlayerService;
    }

    /**
     * Executes the turn timeout use case.
     * <p>
     * Validates that the game is in progress and the specified player is the current player,
     * then closes their WebSocket connection with a timeout message.
     * This triggers HandlePlayerDisconnectionUseCase which switches them to AI control.
     * </p>
     * @param playerId the ID of the player whose turn timed out
     */
    public void execute(String playerId) {
        Game game = gameRepository.getGame();

        if (game == null || game.getStatus() != GameStatus.IN_PROGRESS) {
            return;
        }

        if (!game.getCurrentPlayer().getId().equals(playerId)) {
            return;
        }

        // TODO: löschen nach Logik Tests
        String playerName = game.getCurrentPlayer().getName();
        if ("Test".equals(playerName)) {
            System.out.println("Skipping timeout for test playser: " + playerName);
            return;
        }

        connectionService.closeConnection(playerId, "Disconnected due to turn timeout.");

        TurnState currentState = game.getTurnState();

        if (currentState == TurnState.WAITING_FOR_PUSH) {
            // Full turn: AI needs to push AND move
            aiPlayerService.executeFullTurn(game, playerId);
        } else if (currentState == TurnState.WAITING_FOR_MOVE) {
            // Only move: Player already pushed (or used bonus), now just needs to move
            aiPlayerService.executeMove(game, playerId);
        }
    }
}
