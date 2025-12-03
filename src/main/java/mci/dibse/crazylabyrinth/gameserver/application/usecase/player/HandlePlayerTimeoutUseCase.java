package mci.dibse.crazylabyrinth.gameserver.application.usecase.player;

import mci.dibse.crazylabyrinth.gameserver.application.port.ConnectionServicePort;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.springframework.stereotype.Service;

/**
 * Use case for handling turn timeout for a player.
 * Closes player connection which triggers AI takeover via HandlePlayerDisconnectionUseCase.
 * Follows single responsibility: orchestrates the turn timeout flow.
 */
@Service
public class HandlePlayerTimeoutUseCase {

    private final GameRepositoryPort gameRepository;
    private final ConnectionServicePort connectionService;

    public HandlePlayerTimeoutUseCase(
            GameRepositoryPort gameRepository,
            ConnectionServicePort connectionService) {
        this.gameRepository = gameRepository;
        this.connectionService = connectionService;
    }

    /**
     * Executes the turn timeout use case.
     * Disconnects the player which will trigger AI takeover.
     * @param playerId ID of the player whose turn timed out
     */
    public void execute(String playerId) {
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

