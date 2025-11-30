package mci.dibse.crazylabyrinth.gameserver.infrastructure.ai;

import mci.dibse.crazylabyrinth.gameserver.application.service.AiDecisionService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameplayService;
import org.springframework.stereotype.Service;

/**
 * Implementation of AI decision logic for the Crazy Labyrinth game.
 * <p>
 * Provides methods to calculate and execute AI moves and turns.
 * </p>
 */
@Service
public class AlgorithmAiDecisionService implements AiDecisionService {

    /**
     * Calculates and executes a move for the current AI player.
     * This method is responsible for calling back into GameplayService
     * to perform the specific actions (Push, Move).
     * @param game The current game state.
     * @param gameplayCallback The service instance to use for executing the calculated commands.
     */
    @Override
    public void performFullTurn(Game game, GameplayService gameplayCallback) {
        // TODO: Implement AI logic for full turn (push + move)
    }

    /**
     * Calculates and executes only the pawn move for the current AI player.
     * Used when a player disconnects or times out after pushing a tile but before moving.
     * @param game The current game state.
     * @param gameplayCallback The service instance to use for executing the calculated commands.
     */
    @Override
    public void performMovePawn(Game game, GameplayService gameplayCallback) {
        // TODO: Implement AI logic for pawn move only
    }
}