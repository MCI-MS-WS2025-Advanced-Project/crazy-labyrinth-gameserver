package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.command.MovePawnCommand;
import mci.dibse.crazylabyrinth.gameserver.application.command.PushTileCommand;
import mci.dibse.crazylabyrinth.gameserver.application.model.AiDecision;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecuteMovePawnUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecutePushTileUseCase;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Application service responsible for AI player automation.
 * <p>
 * Orchestrates AI decision-making and action execution.
 * This is an application-level concern - the AI is a player of the game,
 * not part of the core game rules. It uses domain services and models
 * to calculate optimal moves and then executes them via use cases.
 * </p>
 * <p>
 * Should only be invoked by GameLifecycleService in response to events,
 * never directly from action handlers.
 * </p>
 */
@Service
public class AIPlayerService {

    private final PathFindingService pathFindingService;
    private final ExecutePushTileUseCase executePushTileUseCase;
    private final ExecuteMovePawnUseCase executeMovePawnUseCase;

    /**
     * Constructs an AIPlayerService with required dependencies.
     * @param pathFindingService domain service for pathfinding
     * @param executePushTileUseCase use case for executing push tile actions
     * @param executeMovePawnUseCase use case for executing move pawn actions
     */
    public AIPlayerService(
            PathFindingService pathFindingService,
            ExecutePushTileUseCase executePushTileUseCase,
            ExecuteMovePawnUseCase executeMovePawnUseCase) {
        this.pathFindingService = pathFindingService;
        this.executePushTileUseCase = executePushTileUseCase;
        this.executeMovePawnUseCase = executeMovePawnUseCase;
    }

    /**
     * Executes a full AI turn (push + move) for the current AI player.
     * Orchestrates the complete workflow: calculate decision and execute actions.
     * @param game the current game state
     * @param playerId the AI player's ID
     */
    public void executeFullTurn(Game game, String playerId) {
        AiDecision decision = calculateFullTurn(game);

        if (decision.isFullTurn()) {
            // Execute push
            AiDecision.PushDecision pushDecision = decision.getPushDecision();
            List<Direction> entrances = calculateTileEntrances(pushDecision.getRotations());
            PushTileCommand pushCmd = new PushTileCommand(
                    pushDecision.getPushIndex(),
                    pushDecision.getPushDirection(),
                    entrances
            );
            executePushTileUseCase.execute(playerId, pushCmd);

            // Execute move
            AiDecision.MoveDecision moveDecision = decision.getMoveDecision();
            MovePawnCommand moveCmd = new MovePawnCommand(moveDecision.getTarget());
            executeMovePawnUseCase.execute(playerId, moveCmd);
        }
    }

    /**
     * Executes an AI move (move only) for the current AI player.
     * Used when a player disconnects or times out after pushing but before moving.
     * @param game the current game state
     * @param playerId the AI player's ID
     */
    public void executeMove(Game game, String playerId) {
        AiDecision decision = calculateMove(game);

        AiDecision.MoveDecision moveDecision = decision.getMoveDecision();
        MovePawnCommand moveCmd = new MovePawnCommand(moveDecision.getTarget());
        executeMovePawnUseCase.execute(playerId, moveCmd);
    }

    /**
     * Calculates a full turn decision for the current AI player.
     * This includes both push and move actions.
     * @param game the current game state
     * @return AiDecision containing the calculated push and move
     */
    private AiDecision calculateFullTurn(Game game) {
        // TODO: Implement sophisticated AI logic for full turn (push + move)
        // This should use pathFindingService to find optimal moves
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
     * @param game the current game state
     * @return AiDecision containing only the calculated move
     */
    private AiDecision calculateMove(Game game) {
        // TODO: Implement sophisticated AI logic for pawn move only
        // This should use pathFindingService to find optimal path to treasure
        // For now, return current position (stay)

        Coordinates currentPos = game.getCurrentPlayer().getCurrentPosition();
        AiDecision.MoveDecision moveDecision = new AiDecision.MoveDecision(currentPos);

        return new AiDecision(moveDecision);
    }

    /**
     * Calculates tile entrances based on number of rotations.
     * This is a simplified version - in a real implementation, this would consider
     * the actual spare tile's current entrances and rotate them.
     * @param rotations number of 90-degree clockwise rotations
     * @return list of directions representing entrances after rotation
     */
    private List<Direction> calculateTileEntrances(int rotations) {
        // TODO: Get actual spare tile entrances and rotate them
        // For now, return a default orientation
        List<Direction> entrances = new ArrayList<>();
        entrances.add(Direction.UP);
        entrances.add(Direction.DOWN);
        return entrances;
    }
}

