package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.domain.model.AiDecision;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;

/**
 * Service interface for AI player decision logic.
 * <p>
 * Calculates AI decisions without executing them, following the Dependency Inversion Principle.
 * The interface depends on domain abstractions (Game, AiDecision) rather than concrete services.
 * </p>
 * <p>
 * Addresses Issue #21: AI Service Interface Violates Dependency Inversion
 * </p>
 */
public interface AiDecisionService {

    /**
     * Calculates a full turn decision for the current AI player.
     * This includes both push and move actions.
     * <p>
     * The returned decision should be executed by the application layer
     * using the appropriate command services.
     * </p>
     * @param game The current game state
     * @return AiDecision containing the calculated push and move
     */
    AiDecision calculateFullTurn(Game game);

    /**
     * Calculates only the pawn move for the current AI player.
     * Used when a player disconnects or times out after pushing a tile but before moving.
     * <p>
     * The returned decision should be executed by the application layer
     * using the appropriate command services.
     * </p>
     * @param game The current game state
     * @return AiDecision containing only the calculated move
     */
    AiDecision calculateMove(Game game);
}