package mci.dibse.crazylabyrinth.gameserver.application.ai;

import mci.dibse.crazylabyrinth.gameserver.application.model.AiDecision;
import mci.dibse.crazylabyrinth.gameserver.domain.model.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Helper class for calculating defensive moves when opponents threaten to win.
 * Finds pushes that block opponent winning paths while validating safety.
 */
@Component
public class DefensiveMoveCalculator {

    private final PathFindingService pathFindingService;
    private final BoardSimulationHelper boardSimulationHelper;
    private final OpponentThreatDetector opponentThreatDetector;

    public DefensiveMoveCalculator(
            BoardSimulationHelper boardSimulationHelper,
            OpponentThreatDetector opponentThreatDetector) {
        this.pathFindingService = new PathFindingService();
        this.boardSimulationHelper = boardSimulationHelper;
        this.opponentThreatDetector = opponentThreatDetector;
    }

    /**
     * Calculates a defensive move that prevents opponents from winning.
     * Evaluates all possible pushes and ensures they don't open new winning paths.
     *
     * @param game the current game state
     * @param board the game board
     * @return the best defensive decision
     */
    public AiDecision calculateDefensiveMove(Game game, Board board) {

   /* public AiDecision calculateDefensiveMove(Game game, Board board, ThreatAnalysis threatAnalysis) {*/

        logDefensiveAction("🛡️  DEFENSIVE MODE: Blocking opponent win!");

        Player aiPlayer = game.getCurrentPlayer();
        Coordinates aiPos = aiPlayer.getCurrentPosition();

        // Find ALL opponents that could win
        List<Player> dangerousOpponents = new ArrayList<>();
        for (Player opponent : game.getPlayers()) {
            if (opponent.getId().equals(aiPlayer.getId())) continue;
            if (opponent.getCurrentTarget() == null) { // All treasures collected
                dangerousOpponents.add(opponent);
            }
        }

        int bestDefenseScore = Integer.MIN_VALUE;
        int bestPushIndex = 1;
        Direction bestPushDirection = Direction.DOWN;
        int bestRotations = 0;
        Coordinates bestMoveTarget = aiPos;

        List<Integer> validIndices = boardSimulationHelper.getValidPushIndices(board);
        Direction[] directions = {Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT};

        // Future
                /*
        for (int pushIndex : validIndices) {
            for (Direction pushDirection : directions) {
                if (!board.canShift(pushIndex, pushDirection)) {
                    continue;
                }

                if (boardSimulationHelper.isReversePush(board, pushIndex, pushDirection)) {
                    continue;
                }


                // Get precomputed danger info!
                ThreatAnalysis.PushDanger pushDanger = threatAnalysis.getPushDanger(pushIndex, pushDirection);

                Tile spareTileAfterAiPush = boardSimulationHelper.getTilePushedOut(board, pushIndex, pushDirection);

                for (int rotations = 0; rotations < 4; rotations++) {
                    List<Direction> rotatedEntrances = boardSimulationHelper.calculateRotatedEntrances(
                            spareTileAfterAiPush.getEntrances(), rotations);

                    Tile rotatedSpareTile = new Tile(
                            spareTileAfterAiPush.getShape(),
                            rotatedEntrances,
                            spareTileAfterAiPush.getTreasure(),
                            spareTileAfterAiPush.getBonus(),
                            false
                    );
                    /*
                    // Use precomputed danger level
                    int defenseScore = pushDanger.getDangerLevel();

                    if (!pushDanger.isSafe()) {
                        logDefensiveAction("   ⚠️  Push " + pushIndex + " " + pushDirection +
                                " (rot " + rotations + ") - Direct wins: " + pushDanger.opponentsWhoCanWinDirectly.size() +
                                ", OnePush wins: " + pushDanger.opponentsWhoCanWinWithOnePush.size());
                    } */



        // Try all possible pushes
        for (int pushIndex : validIndices) {
            for (Direction pushDirection : directions) {
                if (!board.canShift(pushIndex, pushDirection)) {
                    continue;
                }

                if (boardSimulationHelper.isReversePush(board, pushIndex, pushDirection)) {
                    continue;
                }

                //Tile spareTileAfterAiPush = boardSimulationHelper.getTilePushedOut(board, pushIndex, pushDirection);

                Tile aiSpareTile = board.getSpareTile();
                for (int rotations = 0; rotations < 4; rotations++) {
                    List<Direction> rotatedEntrances = boardSimulationHelper.calculateRotatedEntrances(
                            aiSpareTile.getEntrances(), rotations);

                    Tile rotatedSpareTile = new Tile(aiSpareTile.getShape(),
                            rotatedEntrances,
                            aiSpareTile.getTreasure(),
                            aiSpareTile.getBonus(),
                            false);

                    int defenseScore = 0;
                    // ================================================================
                    // Check opponent threats
                    // ================================================================
                    for (Player opponent : dangerousOpponents) {
                        Coordinates opponentPos = opponent.getCurrentPosition();
                        Coordinates opponentHome = opponent.getHomePosition();
                        // Where is opponent AFTER this AI push?
                        Coordinates opponentPosAfterPush = boardSimulationHelper.calculatePositionAfterPush(
                                opponentPos, pushIndex, pushDirection,
                                board.getRows(), board.getCols()
                        );

                        // ============================================================
                        // CHECK 1: Can opponent win DIRECTLY (without another push)?
                        // ============================================================
                        List<Coordinates> directPath = pathFindingService.findPathAfterVirtualPushWithTile(
                                board, pushIndex, pushDirection, rotatedSpareTile,
                                opponentPosAfterPush, opponentHome
                        );

                        if (directPath != null && !directPath.isEmpty() &&
                                directPath.contains(opponentHome)) {
                            // After this push opponent can win directly!
                            defenseScore -= 50000; // Massive penalty
                            logDefensiveAction("   ❌ Push " + pushIndex + " " + pushDirection +
                                    " opens DIRECT path for opponent!");
                            break;
                        }


                        // ============================================================
                        // CHECK 2: Can opponent win with ONE more push?
                        // ============================================================
                        if (opponentThreatDetector.canOpponentWinAfterThisPush(
                                board, pushIndex, pushDirection, rotations,
                                opponent, opponentPosAfterPush)) {
                            // Opponent can still win with one push
                            defenseScore -= 20000; // Penalty
                            logDefensiveAction("   ⚠️  Push " + pushIndex + " " + pushDirection +
                                    " allows opponent to win with one push!");
                            break;
                        }

                        // This push successfully blocks the opponent!
                        defenseScore += 10000;
                    }

                    // ============================================================
                    // CALCULATE AI'S POSITION AND MOVE TARGET AFTER PUSH
                    // ============================================================
                    Coordinates aiPosAfterPush = boardSimulationHelper.calculatePositionAfterPush(
                            aiPos, pushIndex, pushDirection,
                            board.getRows(), board.getCols()
                    );

                    Coordinates moveTarget = aiPosAfterPush; // Default: stay where we land

                    // ============================================================
                    // BONUS: Get closer to our own treasure (or home)
                    // ============================================================
                    Treasure aiTarget = aiPlayer.getCurrentTarget();
                    Coordinates targetPos;

                    if (aiTarget != null) {
                        // We still need treasures
                        targetPos = boardSimulationHelper.findTreasurePosition(board, aiTarget);
                    } else {
                        // All treasures collected, go home
                        targetPos = aiPlayer.getHomePosition();
                    }

                    if (targetPos != null) {
                        // Calculate distance improvement
                        double distBefore = boardSimulationHelper.calculateDistance(aiPos, targetPos);
                        double distAfter = boardSimulationHelper.calculateDistance(aiPosAfterPush, targetPos);

                        if (distAfter < distBefore) {
                            defenseScore += 500; // Bonus for getting closer
                        }

                        // Try to find path to treasure/home
                        List<Coordinates> pathToTarget = pathFindingService.findPathAfterVirtualPushWithTile(
                                board, pushIndex, pushDirection, rotatedSpareTile,
                                aiPosAfterPush, targetPos
                        );

                        if (pathToTarget != null && !pathToTarget.isEmpty()) {
                            // Find best unoccupied position along the path
                            for (int i = pathToTarget.size() - 1; i >= 0; i--) {
                                Coordinates candidate = pathToTarget.get(i);

                                //TODO: durch Funktion ersetzen?

                                // Calculate where other players will be after this push
                                boolean occupied = false;
                                for (Player player : game.getPlayers()) {
                                    if (player.getId().equals(aiPlayer.getId())) continue;

                                    Coordinates playerPosAfterPush = boardSimulationHelper.calculatePositionAfterPush(
                                            player.getCurrentPosition(),
                                            pushIndex, pushDirection,
                                            board.getRows(), board.getCols()
                                    );

                                    if (playerPosAfterPush.equals(candidate)) {
                                        occupied = true;
                                        break;
                                    }
                                }

                                if (!occupied) {
                                    moveTarget = candidate;

                                    // Extra bonus if we can reach treasure!
                                    if (candidate.equals(targetPos)) {
                                        defenseScore += 1000;
                                    }
                                    break;
                                }
                            }
                        }
                    }

                    // Update best option
                    if (defenseScore > bestDefenseScore) {
                        bestDefenseScore = defenseScore;
                        bestPushIndex = pushIndex;
                        bestPushDirection = pushDirection;
                        bestRotations = rotations;
                        bestMoveTarget = moveTarget;
                    }
                }
            }
        }

        // TODO: Log entfernen oder final ersetzen?
        // Log result
        if (bestDefenseScore >= 10000) {
            logDefensiveAction("🛡️  Safe defensive push found! Score: " + bestDefenseScore);
        } else if (bestDefenseScore > -20000) {
            logDefensiveAction("⚠️  No completely safe push found. Best option score: " + bestDefenseScore);
            logDefensiveAction("   🎯 Opponent can win with one more push, but we delay it!");
        } else {
            logDefensiveAction("💀 No safe defensive push found! Best score: " + bestDefenseScore);
            logDefensiveAction("   ☠️  Opponent can win directly - choosing least bad option");
        }

        // Check if best move target is occupied by another player
        if (isPositionOccupied(game, bestMoveTarget, aiPlayer.getId())) {
            logDefensiveAction("   ⚠️  Defensive target occupied, staying in place");
            bestMoveTarget = aiPos; // Stay at current position instead
        }

        return new AiDecision(
                new AiDecision.PushDecision(bestPushIndex, bestPushDirection, bestRotations),
                new AiDecision.MoveDecision(bestMoveTarget)
        );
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
     * Logs defensive actions to console for debugging.
     *
     * @param message the message to log
     */
    private void logDefensiveAction(String message) {
        System.out.println(message);
    }
}