package mci.dibse.crazylabyrinth.gameserver.infrastructure.ai;

import mci.dibse.crazylabyrinth.gameserver.application.service.AiDecisionService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.AiDecision;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.shared.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.Direction;
import org.springframework.stereotype.Service;

/**
 * Implementation of AI decision logic for the Crazy Labyrinth game.
 * <p>
 * Calculates AI decisions based on game state without executing them.
 * This follows the Dependency Inversion Principle by separating decision
 * calculation from execution.
 * </p>
 * <p>
 * Addresses Issue #21: AI Service Interface Violates Dependency Inversion
 * </p>
 */
@Service
public class AlgorithmAiDecisionService implements AiDecisionService {

    /**
     * Calculates a full turn decision for the current AI player.
     * This includes both push and move actions.
     * @param game The current game state
     * @return AiDecision containing the calculated push and move
     */
    @Override
    public AiDecision calculateFullTurn(Game game) {
        // TODO: Implement sophisticated AI logic for full turn (push + move)
        // For now, return a simple random decision

        // Simple strategy: push at random valid location, move to current position (stay)
        int pushIndex = 1; // TODO: Calculate optimal push
        Direction pushDirection = Direction.DOWN; // TODO: Calculate optimal direction
        int rotations = 0; // TODO: Calculate optimal rotation

        Coordinates currentPos = game.getCurrentPlayer().getCurrentPosition();

        AiDecision.PushDecision pushDecision = new AiDecision.PushDecision(pushIndex, pushDirection, rotations);
        AiDecision.MoveDecision moveDecision = new AiDecision.MoveDecision(currentPos);

        return new AiDecision(pushDecision, moveDecision);
    }

    /**
     * Calculates only the pawn move for the current AI player.
     * Used when a player disconnects or times out after pushing a tile but before moving.
     * @param game The current game state
     * @return AiDecision containing only the calculated move
     */
    @Override
    public AiDecision calculateMove(Game game) {
        // TODO: Implement sophisticated AI logic for pawn move only
        // For now, return current position (stay)

        Coordinates currentPos = game.getCurrentPlayer().getCurrentPosition();
        AiDecision.MoveDecision moveDecision = new AiDecision.MoveDecision(currentPos);

        return new AiDecision(moveDecision);
    }
}