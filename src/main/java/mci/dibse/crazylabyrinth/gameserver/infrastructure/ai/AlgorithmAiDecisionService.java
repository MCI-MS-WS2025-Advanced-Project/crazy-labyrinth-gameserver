package mci.dibse.crazylabyrinth.gameserver.infrastructure.ai;

import mci.dibse.crazylabyrinth.gameserver.application.service.AiDecisionService;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerActionService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import org.springframework.stereotype.Service;

/**
 * Implementation of AI decision logic for the Crazy Labyrinth game.
 * <p>
 * Provides methods to calculate and execute AI moves and turns.
 * Uses PlayerActionService to execute calculated moves, avoiding circular dependencies.
 * </p>
 */
@Service
public class AlgorithmAiDecisionService implements AiDecisionService {

    private final PlayerActionService playerActionService;

    /**
     * Constructs an AlgorithmAiDecisionService with required dependencies.
     * @param playerActionService service for executing player actions
     */
    public AlgorithmAiDecisionService(PlayerActionService playerActionService) {
        this.playerActionService = playerActionService;
    }

    /**
     * Calculates and executes a full turn for the current AI player.
     * This includes both push and move actions.
     * @param game The current game state.
     */
    @Override
    public void performFullTurn(Game game) {
        // TODO: Implement AI logic for full turn (push + move)
        // Use playerActionService.pushTile(...) and playerActionService.movePawn(...)
    }

    /**
     * Calculates and executes only the pawn move for the current AI player.
     * Used when a player disconnects or times out after pushing a tile but before moving.
     * @param game The current game state.
     */
    @Override
    public void performMovePawn(Game game) {
        // TODO: Implement AI logic for pawn move only
        // Use playerActionService.movePawn(...)
    }
}