package mci.dibse.crazylabyrinth.gameserver.application.ai;

import mci.dibse.crazylabyrinth.gameserver.application.model.AiDecision;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Board;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;
import org.springframework.stereotype.Component;


import java.util.List;

/**
 * Main AI strategy orchestrator.
 * Implements the 3-priority decision logic:
 * 1. WINNING: Can AI win? → Go home
 * 2. DEFENSE: Can opponent win? → Block them
 * 3. OFFENSE: Normal play → Collect treasures (greedy algorithm)
 */
@Component
public class AIStrategySelector {

    private final PathFindingService pathFindingService;
    private final BoardSimulationHelper boardSimulationHelper;
    private final OpponentThreatDetector opponentThreatDetector;
    private final DefensiveMoveCalculator defensiveMoveCalculator;
    private final PathEvaluator pathEvaluator;

    public AIStrategySelector(
            BoardSimulationHelper boardSimulationHelper,
            OpponentThreatDetector opponentThreatDetector,
            DefensiveMoveCalculator defensiveMoveCalculator,
            PathEvaluator pathEvaluator) {
        this.pathFindingService = new PathFindingService();
        this.boardSimulationHelper = boardSimulationHelper;
        this.opponentThreatDetector = opponentThreatDetector;
        this.defensiveMoveCalculator = defensiveMoveCalculator;
        this.pathEvaluator = pathEvaluator;
    }

    /**
     * Calculates the complete turn decision for the AI player.
     * Implements 3-priority logic: Winning → Defense → Offense
     *
     * @param game the current state of the game
     * @return the calculated decision for the AI player's turn
     */
    public AiDecision calculateFullTurn(Game game) {
        Player currentPlayer = game.getCurrentPlayer();
        Coordinates playerPosition = currentPlayer.getCurrentPosition();
        Board board = game.getBoard();
        Treasure targetTreasure = currentPlayer.getCurrentTarget();
        Coordinates treasurePosition = boardSimulationHelper.findTreasurePosition(board, targetTreasure);

        // TODO: entfernen?
        // Log: Prüfe LastPush
        if (board.getLastPush() != null) {
            logStrategyAction("🔍 Last push was: Index " + board.getLastPush().index() +
                    ", Direction " + board.getLastPush().direction());
        } else {
            logStrategyAction("🔍 No previous push (first turn)");
        }


        // PRIORITY 1: WINNING - Can AI win by going home?
        if (targetTreasure == null) { // All treasures collected
            AiDecision homeDecision = calculateMoveToHome(game, currentPlayer, playerPosition);

            if (canAiWinWithThisMove(game, board, homeDecision)) {
                logStrategyAction("🏆 AI CAN WIN! Going for victory!");
                return homeDecision;
            }
        }


        // PRIORITY 2: DEFENSE - Can opponent win? Block them!
        // Future
        /*
        ThreatAnalysis threatAnalysis = opponentThreatDetector.analyzeAllThreats(game, board);
        if (threatAnalysis.anyThreatExists()) {
            return defensiveMoveCalculator.calculateDefensiveMove(game, board, threatAnalysis);
        } */


        if (opponentThreatDetector.canOpponentWinNextTurn(game, board)) {
            return defensiveMoveCalculator.calculateDefensiveMove(game, board);
        }


        // PRIORITY 3: OFFENSE - Normal treasure hunting

        // If no treasures left and no opponent threat, go home
        if (targetTreasure == null) {
            return calculateMoveToHome(game, currentPlayer, playerPosition);
        }

        // If treasure not found (should not happen), stay in place
        if (treasurePosition == null) {
            logStrategyAction("treasurePosition = null!!!");
            return new AiDecision(
                    new AiDecision.PushDecision(1, Direction.DOWN, 0),
                    new AiDecision.MoveDecision(playerPosition)
            );
        }

        // offensive Greedy Algorithm
        return calculateOffensiveMove(game, board, currentPlayer, playerPosition, treasurePosition);
    }

    /**
     * Calculates the pawn move decision for the AI player (move-only, no push).
     *
     * @param game the current state of the game
     * @return the calculated move decision for the AI player
     */
    public AiDecision calculateMove(Game game) {
        Player currentPlayer = game.getCurrentPlayer();
        Coordinates currentPos = currentPlayer.getCurrentPosition();

        Treasure targetTreasure = currentPlayer.getCurrentTarget();
        Coordinates target;

        if (targetTreasure == null) {
            // No treasures left, go home
            target = currentPlayer.getHomePosition();
        } else {
            // Find treasure position
            target = boardSimulationHelper.findTreasurePosition(game.getBoard(), targetTreasure);
            if (target == null) {
                // Treasure not found, stay in place
                return new AiDecision(new AiDecision.MoveDecision(currentPos));
            }
        }

        List<Coordinates> path = pathFindingService.findPath(
                game.getBoard(),
                currentPos,
                target
        );

        // Find best unoccupied position along the path
        Coordinates moveTarget = findBestUnoccupiedPosition(game, path, target, currentPlayer.getId());

        return new AiDecision(new AiDecision.MoveDecision(moveTarget));
    }

    // ===================================================================
    // PRIVATE HELPER METHODS
    // ===================================================================

    /**
     * Calculates offensive move when no treasures are left (return home).
     *
     * @param game the game state
     * @param player the AI player
     * @param currentPos the current position
     * @return the best decision to reach home
     */
    private AiDecision calculateMoveToHome(Game game, Player player, Coordinates currentPos) {
        Coordinates homePosition = player.getHomePosition();
        Board board = game.getBoard();

        int bestScore = -1;
        int bestPushIndex = 1;
        Direction bestPushDirection = Direction.DOWN;
        int bestRotations = 0;
        Coordinates bestMoveTarget = currentPos;
        List<Coordinates> bestPath = null;

        List<Integer> validIndices = boardSimulationHelper.getValidPushIndices(board);
        Direction[] directions = {Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT};

        boolean bestPushMovesAI = false;

        for (int pushIndex : validIndices) {
            for (Direction pushDirection : directions) {
                if (!board.canShift(pushIndex, pushDirection)) {
                    continue;
                }

                if (boardSimulationHelper.isReversePush(board, pushIndex, pushDirection)) {
                    continue;
                }

                for (int rotations = 0; rotations < 4; rotations++) {
                    List<Direction> rotatedEntrances = boardSimulationHelper.calculateRotatedEntrances(
                            board.getSpareTile().getEntrances(),
                            rotations
                    );

                    Coordinates newPlayerPos = boardSimulationHelper.calculatePositionAfterPush(
                            currentPos,
                            pushIndex,
                            pushDirection,
                            board.getRows(),
                            board.getCols()
                    );

                    boolean pushMovesAI = !newPlayerPos.equals(currentPos);

                    List<Coordinates> path = pathFindingService.findPathAfterVirtualPush(
                            board,
                            pushIndex,
                            pushDirection,
                            rotatedEntrances,
                            newPlayerPos,
                            homePosition
                    );

                    int score = pathEvaluator.evaluatePath(path, homePosition);

                    if(score == 0 && pushMovesAI) {
                        score = 50;
                    }

                    boolean shouldUpdate = false;
                    if (score > bestScore) {
                        shouldUpdate = true;
                    } else if (score == bestScore && score == 0) {
                        if (pushMovesAI && !bestPushMovesAI) {
                            shouldUpdate = true;
                        }
                    }

                    if (shouldUpdate) {
                        bestScore = score;
                        bestPushIndex = pushIndex;
                        bestPushDirection = pushDirection;
                        bestRotations = rotations;
                        bestPath = path;
                        bestPushMovesAI = pushMovesAI;
                    }
                }
            }
        }

        // Find best unoccupied position along the path
        bestMoveTarget = findBestUnoccupiedPositionAfterPush(game, bestPath, homePosition, player.getId(),
                bestPushIndex, bestPushDirection);

        return new AiDecision(
                new AiDecision.PushDecision(bestPushIndex, bestPushDirection, bestRotations),
                new AiDecision.MoveDecision(bestMoveTarget)
        );
    }

    /**
     * Calculates offensive move for normal treasure hunting (greedy algorithm).
     *
     * @param game the game state
     * @param board the game board
     * @param currentPlayer the AI player
     * @param playerPosition the current player position
     * @param treasurePosition the target treasure position (BEFORE push)
     * @return the best offensive decision
     */
    private AiDecision calculateOffensiveMove(
            Game game,
            Board board,
            Player currentPlayer,
            Coordinates playerPosition,
            Coordinates treasurePosition) {

        int bestScore = -1;
        int bestPushIndex = 1;
        Direction bestPushDirection = Direction.DOWN;
        int bestRotations = 0;
        Coordinates bestMoveTarget = playerPosition;
        List<Coordinates> bestPath = null;
        Coordinates bestTreasurePosAfterPush = treasurePosition;

        boolean bestPushMovesAI = false;

        List<Integer> validIndices = boardSimulationHelper.getValidPushIndices(board);
        Direction[] directions = {Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT};

        for (int pushIndex : validIndices) {
            for (Direction pushDirection : directions) {
                if (!board.canShift(pushIndex, pushDirection)) {
                    continue;
                }

                // Check reverse Push
                if (boardSimulationHelper.isReversePush(board, pushIndex, pushDirection)) {
                    logStrategyAction("   ⚠️  Skipping reverse push: " + pushIndex + " " + pushDirection);
                    continue;
                }

                for (int rotations = 0; rotations < 4; rotations++) {
                    List<Direction> rotatedEntrances = boardSimulationHelper.calculateRotatedEntrances(
                            board.getSpareTile().getEntrances(),
                            rotations
                    );

                    Coordinates newPlayerPos = boardSimulationHelper.calculatePositionAfterPush(
                            playerPosition,
                            pushIndex,
                            pushDirection,
                            board.getRows(),
                            board.getCols()
                    );

                    boolean pushMovesAI= !newPlayerPos.equals(playerPosition);

                    // Calculate where treasure will be AFTER this push!
                    Coordinates treasurePosAfterPush = boardSimulationHelper.calculatePositionAfterPush(
                            treasurePosition,
                            pushIndex,
                            pushDirection,
                            board.getRows(),
                            board.getCols()
                    );

                    List<Coordinates> path = pathFindingService.findPathAfterVirtualPush(
                            board,
                            pushIndex,
                            pushDirection,
                            rotatedEntrances,
                            newPlayerPos,
                            treasurePosAfterPush
                    );

                    int score = pathEvaluator.evaluatePath(path, treasurePosAfterPush);  // Evaluate with NEW position

                    // no path found, but AI is moved --> hopefully a better position for next round
                    if (score == 0 && pushMovesAI) {
                        score = 50;
                        logStrategyAction("No path found, but push moves AI --> small bonus");
                    }

                    boolean shouldUpdate = false;

                    if (score > bestScore) {
                        // Better score → always update
                        shouldUpdate = true;
                    } else if (score == bestScore && score == 0) {
                        // Same score (both 0) → prefer push that moves AI
                        if (pushMovesAI && !bestPushMovesAI) {
                            shouldUpdate = true;
                            logStrategyAction("   💡 Same score, but this push moves AI (better!)");
                        }
                    }

                    if (shouldUpdate) {
                        bestScore = score;
                        bestPushIndex = pushIndex;
                        bestPushDirection = pushDirection;
                        bestRotations = rotations;
                        bestPath = path;
                        bestTreasurePosAfterPush = treasurePosAfterPush;
                        bestPushMovesAI = pushMovesAI;

                        // TODO: get rid of DEBUG LOG or make it right for better control at the end
                        System.out.println("   🎯 New best push found:");
                        System.out.println("      Push: " + pushIndex + " " + pushDirection + " (Rot " + rotations + ")");
                        System.out.println("      Score: " + score);
                        System.out.println("      Treasure after push: Column " + (treasurePosAfterPush.column() + 1) +
                                ", Row " + (treasurePosAfterPush.row() + 1));
                        System.out.println("      Path length: " + (path != null ? path.size() : "null"));
                        System.out.println("      Path contains treasure: " +
                                (path != null && path.contains(treasurePosAfterPush)));
                    }
                }
            }
        }

        // TODO: get rid of DEBUG LOG or make it right for better control at the end
        System.out.println("   📊 Final decision:");
        System.out.println("      Best treasure pos: Column " + (bestTreasurePosAfterPush.column() + 1) +
                ", Row " + (bestTreasurePosAfterPush.row() + 1));
        System.out.println("      Move target: Column " + (bestMoveTarget.column() + 1) +
                ", Row " + (bestMoveTarget.row() + 1));
        System.out.println("      Are they the same? " + bestTreasurePosAfterPush.equals(bestMoveTarget));


        // Find best unoccupied position along the path
        if (bestPath != null && !bestPath.isEmpty() && bestPath.contains(bestTreasurePosAfterPush)) {


            // Check if treasure position is occupied after push
            if (!isPositionOccupiedAfterPush(game, bestTreasurePosAfterPush, currentPlayer.getId(),
                    bestPushIndex, bestPushDirection)) {
                bestMoveTarget = bestTreasurePosAfterPush;
            } else {
                // Treasure position occupied, find alternative
                bestMoveTarget = findBestUnoccupiedPositionAfterPush(
                        game, bestPath, bestTreasurePosAfterPush, currentPlayer.getId(),
                        bestPushIndex, bestPushDirection
                );
            }

        } else {
            // Treasure not directly reachable, find closest unoccupied position
            Coordinates closestToTreasure = pathEvaluator.findClosestReachableToTreasure(
                    board, bestPushIndex, bestPushDirection,
                    boardSimulationHelper.calculateRotatedEntrances(
                            board.getSpareTile().getEntrances(), bestRotations),
                    boardSimulationHelper.calculatePositionAfterPush(
                            playerPosition, bestPushIndex, bestPushDirection,
                            board.getRows(), board.getCols()),
                    bestTreasurePosAfterPush);

            if (!isPositionOccupiedAfterPush(game, closestToTreasure, currentPlayer.getId(),
                    bestPushIndex, bestPushDirection)) {
                bestMoveTarget = closestToTreasure;
            } else {
                bestMoveTarget = findBestUnoccupiedPositionAfterPush(
                        game, bestPath, closestToTreasure, currentPlayer.getId(),
                        bestPushIndex, bestPushDirection
                );
            }

        }

        AiDecision.PushDecision pushDecision = new AiDecision.PushDecision(
                bestPushIndex,
                bestPushDirection,
                bestRotations
        );
        AiDecision.MoveDecision moveDecision = new AiDecision.MoveDecision(bestMoveTarget);

        return new AiDecision(pushDecision, moveDecision);
    }

    /**
     * Checks if the AI can win with a given decision (push&move).
     * Only relevant for full turns, where a push has to be simulated.
     *
     * @param game the game state
     * @param board the game board
     * @param decision the decision to evaluate
     * @return true if AI can win with this decision
     */
    private boolean canAiWinWithThisMove(Game game, Board board, AiDecision decision) {
        if (!decision.isFullTurn()) {
            return false;
        }

        Player aiPlayer = game.getCurrentPlayer();
        Coordinates aiHome = aiPlayer.getHomePosition();

        // Simulate the push
        AiDecision.PushDecision push = decision.getPushDecision();
        List<Direction> rotatedEntrances = boardSimulationHelper.calculateRotatedEntrances(
                board.getSpareTile().getEntrances(),
                push.getRotations()
        );

        // Where is AI after push?
        Coordinates aiPosAfterPush = boardSimulationHelper.calculatePositionAfterPush(
                aiPlayer.getCurrentPosition(),
                push.getPushIndex(),
                push.getPushDirection(),
                board.getRows(),
                board.getCols()
        );

        // Can AI reach home from there?
        List<Coordinates> pathToHome = pathFindingService.findPathAfterVirtualPush(
                board,
                push.getPushIndex(),
                push.getPushDirection(),
                rotatedEntrances,
                aiPosAfterPush,
                aiHome
        );

        // Win = path exists and contains home
        boolean canWin = pathToHome != null &&
                !pathToHome.isEmpty() &&
                pathToHome.contains(aiHome);

        if (canWin) {
            logStrategyAction("🏆 This move leads to VICTORY!");
        }

        return canWin;
    }

    /**
     * Checks if a position is occupied by another player.
     *
     * @param game the game state
     * @param position the position to check
     * @param excludePlayerId the player ID to exclude (typically the AI itself)
     * @return true if position is occupied by another player
     */
    private boolean isPositionOccupied(Game game, Coordinates position, String excludePlayerId) {
        for (Player player : game.getPlayers()) {
            if (player.getId().equals(excludePlayerId)) {
                continue; // Skip the AI itself
            }
            if (player.getCurrentPosition().equals(position)) {
                return true; // Position is occupied by another player
            }
        }
        return false;
    }

    /**
     * Finds the best unoccupied position from a path.
     * If target is occupied, finds the closest unoccupied position along the path.
     *
     * @param game the game state
     * @param path the path to traverse
     * @param target the desired target position
     * @param currentPlayerId the current player's ID
     * @return the best unoccupied position (or current position if path is null/empty)
     */
    private Coordinates findBestUnoccupiedPosition(
            Game game,
            List<Coordinates> path,
            Coordinates target,
            String currentPlayerId) {

        // If no path exists, stay at current position
        if (path == null || path.isEmpty()) {
            return game.getPlayer(currentPlayerId).getCurrentPosition();
        }

        // If target is reachable and unoccupied, go there
        if (path.contains(target) && !isPositionOccupied(game, target, currentPlayerId)) {
            return target;
        }

        // Target is occupied or not reachable -> find closest unoccupied position along path
        for (int i = path.size() - 1; i >= 0; i--) {
            Coordinates candidate = path.get(i);
            if (!isPositionOccupied(game, candidate, currentPlayerId)) {
                logStrategyAction("   ⚠️  Target occupied, moving to alternative position: " +
                        "Column " + (candidate.column() + 1) + ", Row " + (candidate.row() + 1));
                return candidate;
            }
        }

        // All positions on path are occupied → stay at current position
        Coordinates currentPos = game.getPlayer(currentPlayerId).getCurrentPosition();
        logStrategyAction("   ⚠️  All positions on path occupied, staying in place");
        return currentPos;
    }

    /**
     * Checks if a position will be occupied AFTER the AI's push.
     *
     * @param game the game state
     * @param position the position to check
     * @param excludePlayerId the player ID to exclude
     * @param pushIndex the push index to simulate
     * @param pushDirection the push direction to simulate
     * @return true if position will be occupied after the push
     */
    private boolean isPositionOccupiedAfterPush(
            Game game,
            Coordinates position,
            String excludePlayerId,
            int pushIndex,
            Direction pushDirection) {

        Board board = game.getBoard();

        for (Player player : game.getPlayers()) {
            if (player.getId().equals(excludePlayerId)) {
                continue;
            }

            // Calculate where opponent will be AFTER our push
            Coordinates opponentPosAfterPush = boardSimulationHelper.calculatePositionAfterPush(
                    player.getCurrentPosition(),
                    pushIndex,
                    pushDirection,
                    board.getRows(),
                    board.getCols()
            );

            if (opponentPosAfterPush.equals(position)) {
                return true; // Position will be occupied!
            }
        }
        return false;
    }

    /**
     * Finds the best unoccupied position to move to after the AI's push.
     * Prefers the target if free, otherwise selects the closest free position
     * on the given path. If all are occupied, stays at the AI's position after the push.
     *
     * @param game the game state
     * @param path the path of reachable positions
     * @param target the desired target position
     * @param currentPlayerId the AI player ID
     * @param pushIndex the push index to simulate
     * @param pushDirection the push direction to simulate
     * @return the best unoccupied position after the push
     */
    private Coordinates findBestUnoccupiedPositionAfterPush(
            Game game,
            List<Coordinates> path,
            Coordinates target,
            String currentPlayerId,
            int pushIndex,
            Direction pushDirection) {

        if (path == null || path.isEmpty()) {
            // Calculate AI position after push
            return boardSimulationHelper.calculatePositionAfterPush(
                    game.getPlayer(currentPlayerId).getCurrentPosition(),
                    pushIndex, pushDirection,
                    game.getBoard().getRows(), game.getBoard().getCols()
            );
        }

        // Check target first
        if (path.contains(target) &&
                !isPositionOccupiedAfterPush(game, target, currentPlayerId, pushIndex, pushDirection)) {
            return target;
        }

        // Find closest unoccupied position along path
        for (int i = path.size() - 1; i >= 0; i--) {
            Coordinates candidate = path.get(i);
            if (!isPositionOccupiedAfterPush(game, candidate, currentPlayerId, pushIndex, pushDirection)) {
                logStrategyAction("   ⚠️  Target occupied after push, moving to: Column " +
                        (candidate.column() + 1) + ", Row " + (candidate.row() + 1));
                return candidate;
            }
        }

        // All occupied → stay at AI's position after push
        Coordinates aiPosAfterPush = boardSimulationHelper.calculatePositionAfterPush(
                game.getPlayer(currentPlayerId).getCurrentPosition(),
                pushIndex, pushDirection,
                game.getBoard().getRows(), game.getBoard().getCols()
        );

        logStrategyAction("   ⚠️  All positions on path occupied after push, staying at: Column " +
                (aiPosAfterPush.column() + 1) + ", Row " + (aiPosAfterPush.row() + 1));
        return aiPosAfterPush;
    }

    /**
     * Logs strategy actions to console for debugging.
     *
     * @param message the message to log
     */
    private void logStrategyAction(String message) {
        System.out.println(message);
    }
}