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
 * Service responsible for automating the actions of AI players in the game.
 */
@Service
public class AIPlayerService {

    private final PathFindingService pathFindingService;
    private final ExecutePushTileUseCase executePushTileUseCase;
    private final ExecuteMovePawnUseCase executeMovePawnUseCase;

    /**
     * Constructs the AIPlayerService with the required dependencies.
     *
     * @param pathFindingService the service for calculating optimal paths
     * @param executePushTileUseCase the use case for executing tile push actions
     * @param executeMovePawnUseCase the use case for executing pawn move actions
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
     * Executes a complete turn for the AI player, including both tile push and pawn move actions.
     *
     * @param game the current state of the game
     * @param playerId the unique identifier of the AI player
     */
    public void executeFullTurn(Game game, String playerId) {
        AiDecision decision = calculateFullTurn(game);

        if (decision.isFullTurn()) {
            AiDecision.PushDecision pushDecision = decision.getPushDecision();
            List<Direction> entrances = calculateTileEntrances(pushDecision.getRotations());
            PushTileCommand pushCmd = new PushTileCommand(
                    pushDecision.getPushIndex(),
                    pushDecision.getPushDirection(),
                    entrances
            );
            executePushTileUseCase.execute(playerId, pushCmd);

            AiDecision.MoveDecision moveDecision = decision.getMoveDecision();
            MovePawnCommand moveCmd = new MovePawnCommand(moveDecision.getTarget());
            executeMovePawnUseCase.execute(playerId, moveCmd);
        }
    }

    /**
     * Executes only the pawn move action for the AI player.
     *
     * @param game the current state of the game
     * @param playerId the unique identifier of the AI player
     */
    public void executeMove(Game game, String playerId) {
        AiDecision decision = calculateMove(game);

        AiDecision.MoveDecision moveDecision = decision.getMoveDecision();
        MovePawnCommand moveCmd = new MovePawnCommand(moveDecision.getTarget());
        executeMovePawnUseCase.execute(playerId, moveCmd);
    }

    /**
     * Calculates the complete turn decision for the AI player, including both push and move actions.
     *
     * @param game the current state of the game
     * @return the calculated decision for the AI player's turn
     */
    private AiDecision calculateFullTurn(Game game) {
        // TODO: Implement sophisticated AI logic for full turn (push + move)
        int pushIndex = 1; // TODO: Calculate optimal push
        Direction pushDirection = Direction.DOWN; // TODO: Calculate optimal direction
        int rotations = 0; // TODO: Calculate optimal rotation

        Coordinates currentPos = game.getCurrentPlayer().getCurrentPosition();

        AiDecision.PushDecision pushDecision = new AiDecision.PushDecision(pushIndex, pushDirection, rotations);
        AiDecision.MoveDecision moveDecision = new AiDecision.MoveDecision(currentPos);

        return new AiDecision(pushDecision, moveDecision);
    }

    /**
     * Calculates the pawn move decision for the AI player.
     *
     * @param game the current state of the game
     * @return the calculated move decision for the AI player
     */
    private AiDecision calculateMove(Game game) {
        // TODO: Implement sophisticated AI logic for pawn move only
        Coordinates currentPos = game.getCurrentPlayer().getCurrentPosition();
        AiDecision.MoveDecision moveDecision = new AiDecision.MoveDecision(currentPos);

        return new AiDecision(moveDecision);
    }

    /**
     * Calculates the possible entrances for a tile based on the number of rotations.
     *
     * @param rotations the number of 90-degree clockwise rotations
     * @return the list of directions representing the tile's entrances after rotation
     */
    private List<Direction> calculateTileEntrances(int rotations) {
        // TODO: Get actual spare tile entrances and rotate them
        List<Direction> entrances = new ArrayList<>();
        entrances.add(Direction.UP);
        entrances.add(Direction.DOWN);
        return entrances;
    }
}
