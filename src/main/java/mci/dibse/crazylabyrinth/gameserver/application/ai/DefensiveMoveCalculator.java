package mci.dibse.crazylabyrinth.gameserver.application.ai;

import mci.dibse.crazylabyrinth.gameserver.application.model.AiDecision;
import mci.dibse.crazylabyrinth.gameserver.domain.model.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.util.ArrayList;
import java.util.List;


/**
 * Helper class for calculating defensive moves when opponents threaten to win.
 * Finds pushes that block opponent winning paths while validating safety.
 */
@Component
public class DefensiveMoveCalculator {

    private final PathFindingService pathFindingService;
    private final BoardSimulationHelper boardSimulationHelper;
    private final OpponentThreatDetector opponentThreatDetector;
    private final MoveTargetHelper moveTargetHelper;

    private static final Logger log = LoggerFactory.getLogger(DefensiveMoveCalculator.class);

    public DefensiveMoveCalculator(
            BoardSimulationHelper boardSimulationHelper,
            OpponentThreatDetector opponentThreatDetector,
            MoveTargetHelper moveTargetHelper) {
        this.pathFindingService = new PathFindingService();
        this.boardSimulationHelper = boardSimulationHelper;
        this.opponentThreatDetector = opponentThreatDetector;
        this.moveTargetHelper = moveTargetHelper;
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
        Player aiPlayer = game.getCurrentPlayer();
        Coordinates aiPos = aiPlayer.getCurrentPosition();

        // Find ALL opponents that could win soon (Home phase)
        List<Player> dangerousOpponents = new ArrayList<>();
        for (Player opponent : game.getPlayers()) {
            if (opponent.getId().equals(aiPlayer.getId())) continue;
            if (opponent.getCurrentTarget() == null) { // All treasures collected -> heading home
                dangerousOpponents.add(opponent);
            }
        }

        // If no dangerous opponents, you can still play "safe offense" or just fallback to offense.
        // But selector probably calls this only when needed.
        if (dangerousOpponents.isEmpty()) {
            // Keep current behavior: just do a normal "progress" move (still push & move).
            // Easiest: no extra defense penalty, let scoring do its job.
        }

        DefenseBest normalBest = findBestDefensiveTurn(game, board, dangerousOpponents, boardSimulationHelper.getValidPushIndices(board), false);

        // If normal defense is not safe AND we have PUSH_FIXED -> try PUSH_FIXED defense
        if ((normalBest == null || !normalBest.safe) && aiPlayer.getAvailableBonuses().contains(BonusType.PUSH_FIXED)) {
            DefenseBest pushFixedBest = findBestDefensiveTurn(
                    game, board, dangerousOpponents,
                    boardSimulationHelper.getValidPushFixedIndices(board),
                    true
            );

            // Prefer PUSH_FIXED if it yields a safe solution, or if normalBest is null
            if (pushFixedBest != null && (pushFixedBest.safe || normalBest == null)) {
                return new AiDecision(
                        AiDecision.BonusDecision.pushFixed(pushFixedBest.pushIndex, pushFixedBest.pushDirection, pushFixedBest.rotations),
                        new AiDecision.MoveDecision(pushFixedBest.moveTarget)
                );
            }
        }

        // Fallback to best normal defense (even if not safe, it's our best shot)
        if (normalBest == null) {
            // absolute fallback: do nothing harmful (still must push & move) -> keep defaults
            return new AiDecision(
                    new AiDecision.PushDecision(1, Direction.DOWN, 0),
                    new AiDecision.MoveDecision(aiPos)
            );
        }

        return new AiDecision(
                new AiDecision.PushDecision(normalBest.pushIndex, normalBest.pushDirection, normalBest.rotations),
                new AiDecision.MoveDecision(normalBest.moveTarget)
        );
    }

    private static class DefenseBest {
        final int score;
        final int pushIndex;
        final Direction pushDirection;
        final int rotations;
        final Coordinates moveTarget;
        final boolean safe; // true = does NOT allow opponent win next turn (after our push)

        private DefenseBest(int score, int pushIndex, Direction pushDirection, int rotations, Coordinates moveTarget, boolean safe) {
            this.score = score;
            this.pushIndex = pushIndex;
            this.pushDirection = pushDirection;
            this.rotations = rotations;
            this.moveTarget = moveTarget;
            this.safe = safe;
        }
    }

    private DefenseBest findBestDefensiveTurn(
            Game game,
            Board board,
            List<Player> dangerousOpponents,
            List<Integer> pushIndices,
            boolean isPushFixedMode
    ) {
        Player aiPlayer = game.getCurrentPlayer();
        Coordinates aiPos = aiPlayer.getCurrentPosition();

        int bestScore = Integer.MIN_VALUE;
        int bestPushIndex = -1;
        Direction bestPushDirection = null;
        int bestRotations = 0;
        Coordinates bestMoveTarget = aiPos;
        boolean bestSafe = false;

        Direction[] directions = {Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT};
        Tile spare = board.getSpareTile();

        for (int pushIndex : pushIndices) {
            for (Direction pushDirection : directions) {

                if (!board.canShift(pushIndex, pushDirection)) continue;
                if (boardSimulationHelper.isReversePush(board, pushIndex, pushDirection)) continue;

                for (int rotations = 0; rotations < 4; rotations++) {

                    // Build rotated spare tile (like in your current code)
                    List<Direction> rotatedEntrances = boardSimulationHelper.calculateRotatedEntrances(spare.getEntrances(), rotations);
                    Tile rotatedSpareTile = new Tile(
                            spare.getShape(),
                            rotatedEntrances,
                            spare.getTreasure(),
                            spare.getBonus(),
                            false
                    );

                    // AI position after this push
                    Coordinates aiPosAfterPush = boardSimulationHelper.calculatePositionAfterPush(
                            aiPos, pushIndex, pushDirection, board.getRows(), board.getCols()
                    );

                    // ----- Threat evaluation (Worst-case over all dangerous opponents) -----
                    boolean opensDirectWin = false;
                    boolean allowsWinInOnePush = false;

                    for (Player opponent : dangerousOpponents) {
                        Coordinates oppPos = opponent.getCurrentPosition();
                        Coordinates oppHome = opponent.getHomePosition();

                        Coordinates oppAfterPush = boardSimulationHelper.calculatePositionAfterPush(
                                oppPos, pushIndex, pushDirection, board.getRows(), board.getCols()
                        );

                        // CHECK 1: "Direct" path exists after our push (opponent can keep it with a harmless push)
                        List<Coordinates> directPath = pathFindingService.findPathAfterVirtualPushWithTile(
                                board, pushIndex, pushDirection, rotatedSpareTile,
                                oppAfterPush, oppHome
                        );

                        if (directPath != null && !directPath.isEmpty() && directPath.contains(oppHome)) {
                            opensDirectWin = true;
                            break; // this candidate is dead anyway
                        }

                        // CHECK 2: opponent can win next turn after our push (opponent push + move)
                        boolean canWinNextTurn = opponentThreatDetector.canOpponentWinAfterThisPush(
                                board, pushIndex, pushDirection, rotations,
                                opponent, oppAfterPush
                        );

                        if (canWinNextTurn) {
                            allowsWinInOnePush = true;
                            // do NOT break; check other opponents too (worst-case)
                        }
                    }

                    if (opensDirectWin) {
                        // NEVER choose a move that opens direct win
                        continue;
                    }

                    // ----- Base scoring -----
                    int defenseScore = 0;

                    // Huge penalty if any opponent can win next turn
                    if (allowsWinInOnePush) {
                        defenseScore -= 50_000;
                    } else {
                        defenseScore += 10_000; // reward "safe" candidates
                    }

                    // ----- AI progress scoring (only secondary) -----
                    Treasure aiTarget = aiPlayer.getCurrentTarget();
                    Coordinates targetPosAfterPush = null;

                    if (aiTarget != null) {
                        // Treasure position BEFORE push
                        Coordinates treasurePos = boardSimulationHelper.findTreasurePosition(board, aiTarget);
                        if (treasurePos != null) {
                            // Treasure shifts with the board -> compute AFTER push
                            targetPosAfterPush = boardSimulationHelper.calculatePositionAfterPush(
                                    treasurePos, pushIndex, pushDirection, board.getRows(), board.getCols()
                            );
                        }
                    } else {
                        // All treasures collected -> go home (fixed edge)
                        targetPosAfterPush = aiPlayer.getHomePosition();
                    }


                    Coordinates moveTarget = aiPosAfterPush;

                    if (targetPosAfterPush != null) {
                        int distBefore = boardSimulationHelper.manhattanDistance(aiPos, targetPosAfterPush);
                        int distAfter = boardSimulationHelper.manhattanDistance(aiPosAfterPush, targetPosAfterPush);
                        if (distAfter < distBefore) defenseScore += 200; // small tie-breaker

                        List<Coordinates> pathToTarget = pathFindingService.findPathAfterVirtualPushWithTile(
                                board, pushIndex, pushDirection, rotatedSpareTile,
                                aiPosAfterPush, targetPosAfterPush
                        );

                        if (pathToTarget != null && !pathToTarget.isEmpty()) {
                            moveTarget = moveTargetHelper.findBestUnoccupiedPositionAfterPush(
                                    game, pathToTarget, targetPosAfterPush,
                                    aiPlayer.getId(), pushIndex, pushDirection, aiPosAfterPush
                            );

                            if (moveTarget.equals(targetPosAfterPush)) {
                                defenseScore += 500; // reaching own target is nice, but not dominant
                            }
                        }
                    }

                    boolean safe = !allowsWinInOnePush;

                    // Deterministic selection:
                    // 1) higher score wins
                    // 2) if equal: prefer safe
                    boolean shouldUpdate = false;
                    if (defenseScore > bestScore) {
                        shouldUpdate = true;
                    } else if (defenseScore == bestScore) {
                        if (safe && !bestSafe) shouldUpdate = true;
                    }

                    if (shouldUpdate) {
                        bestScore = defenseScore;
                        bestPushIndex = pushIndex;
                        bestPushDirection = pushDirection;
                        bestRotations = rotations;
                        bestMoveTarget = moveTarget;
                        bestSafe = safe;
                    }
                }
            }
        }

        if (bestPushIndex == -1) return null;

        // Final guard: move target must not be occupied AFTER the chosen push
        if (moveTargetHelper.isPositionOccupiedAfterPush(game, bestMoveTarget, aiPlayer.getId(), bestPushIndex, bestPushDirection)) {
            log.warn("Defensive move target occupied after push -> fallback to aiPosAfterPush");
            bestMoveTarget = boardSimulationHelper.calculatePositionAfterPush(
                    aiPos, bestPushIndex, bestPushDirection, board.getRows(), board.getCols()
            );
        }

        return new DefenseBest(bestScore, bestPushIndex, bestPushDirection, bestRotations, bestMoveTarget, bestSafe);
    }



    // deprecated
    /*
    public AiDecision calculateDefensiveMove(Game game, Board board) {
        Player aiPlayer = game.getCurrentPlayer();
        Coordinates aiPos = aiPlayer.getCurrentPosition();

        boolean opensDirectWin = false;
        boolean allowsWinInOnePush = false;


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

        // Try all possible pushes
        for (int pushIndex : validIndices) {
            for (Direction pushDirection : directions) {
                if (!board.canShift(pushIndex, pushDirection)) {
                    continue;
                }

                if (boardSimulationHelper.isReversePush(board, pushIndex, pushDirection)) {
                    continue;
                }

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

                    // Check opponent threats
                    for (Player opponent : dangerousOpponents) {
                        Coordinates opponentPos = opponent.getCurrentPosition();
                        Coordinates opponentHome = opponent.getHomePosition();
                        // Where is opponent AFTER this AI push?
                        Coordinates opponentPosAfterPush = boardSimulationHelper.calculatePositionAfterPush(
                                opponentPos, pushIndex, pushDirection,
                                board.getRows(), board.getCols()
                        );


                        // CHECK 1: Can opponent win DIRECTLY (without another push)?
                        List<Coordinates> directPath = pathFindingService.findPathAfterVirtualPushWithTile(
                                board, pushIndex, pushDirection, rotatedSpareTile,
                                opponentPosAfterPush, opponentHome
                        );

                        if (directPath != null && !directPath.isEmpty() &&
                                directPath.contains(opponentHome)) {
                            // After this push opponent can win directly!
                            defenseScore -= 50000; // Massive penalty
                            log.debug("Push " + pushIndex + " " + pushDirection +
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
                            log.debug("Push " + pushIndex + " " + pushDirection +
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

                    //TODO: Improve - Move still to best position for treasure or get bonus
                    Coordinates moveTarget = aiPosAfterPush; // Default: stay where we land

                    // BONUS: Get closer to our own treasure (or home)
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
                        int distBefore = boardSimulationHelper.manhattanDistance(aiPos, targetPos);
                        int distAfter = boardSimulationHelper.manhattanDistance(aiPosAfterPush, targetPos);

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
            log.warn("Bot has found safe defensive push! PushIndex: " + bestPushIndex + ", PushDirection: " + bestPushDirection + " bestRotation: " + bestRotations);
        } else if (bestDefenseScore > -20000) {
            log.warn("No completely safe push found: Opponent can still win, but Bot selects the least dangerous push!");
        } else {
            log.warn("No safe defensive push found: Opponent can win directly!");
        }

        // Check if best move target is occupied by another player
        if (moveTargetHelper.isPositionOccupied(game, bestMoveTarget, aiPlayer.getId())) {
            log.warn("Defensive move target is occupied: Bot stays at current position!");
            bestMoveTarget = aiPos;
        }

        return new AiDecision(
                new AiDecision.PushDecision(bestPushIndex, bestPushDirection, bestRotations),
                new AiDecision.MoveDecision(bestMoveTarget)
        );
    }*/

}