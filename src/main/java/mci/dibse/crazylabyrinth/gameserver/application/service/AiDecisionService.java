package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;

/**
 * Service interface for AI player decision logic.
 * <p>
 * Provides methods to calculate and execute AI moves and turns.
 * AI service has access to PlayerActionService to execute moves, removing circular dependency.
 * </p>
 */
public interface AiDecisionService {

    /**
     * Calculates and executes a full turn for the current AI player.
     * This includes both push and move actions.
     * @param game The current game state.
     */
    void performFullTurn(Game game);

    /**
     * Calculates and executes only the pawn move for the current AI player.
     * Used when a player disconnects or times out after pushing a tile but before moving.
     * @param game The current game state.
     */
    void performMovePawn(Game game);
}