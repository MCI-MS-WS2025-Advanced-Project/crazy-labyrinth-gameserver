package mci.dibse.crazylabyrinth.gameserver.idea.application.service;

import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.Game;

public interface AiDecisionService {

    /**
     * Calculates and executes a move for the current AI player.
     * This method is responsible for calling back into GameplayService
     * to perform the specific actions (Push, Move).
     *
     * @param game The current game state.
     * @param gameplayCallback The service instance to use for executing the calculated commands.
     */
    void performFullTurn(Game game, GameplayService gameplayCallback);

    /**
     * Calculates and executes only the pawn move for the current AI player.
     * Used when a player disconnects or times out after pushing a tile but before moving.
     *
     * @param game The current game state.
     * @param gameplayCallback The service instance to use for executing the calculated commands.
     */
    void performMovePawn(Game game, GameplayService gameplayCallback);
}