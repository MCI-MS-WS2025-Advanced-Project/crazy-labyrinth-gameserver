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
 * Calculates defensive AI turns for situations where opponents are close to winning.
 * <p>
 * The calculator evaluates candidate pushes (including spare-tile rotations) and rejects any move
 * that would open an immediate winning path for a dangerous opponent. Remaining candidates are
 * scored to prefer "safe" outcomes (no opponent win on the next turn) while still allowing some
 * secondary progress towards the AI's own objective (treasure or home).
 * </p>
 *
 * <p>
 * If the AI owns a {@link BonusType#PUSH_FIXED} bonus, the calculator can additionally evaluate
 * otherwise forbidden push indices as a fallback when no safe normal defense exists.
 * </p>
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
     * Computes the best defensive turn for the current AI player.
     * <p>
     * The method identifies "dangerous" opponents (currently in the home phase, i.e. {@code currentTarget == null})
     * and searches for a push + rotation + move target that minimizes the risk of enabling an opponent win.
     * </p>
     *
     * <p>
     * Strategy:
     * <ol>
     *   <li>Search best defensive candidate among standard valid push indices.</li>
     *   <li>If the best normal candidate is unsafe (or none exists) and the AI has {@link BonusType#PUSH_FIXED},
     *       search again among push-fixed indices and return a push-fixed bonus decision if it yields a safe (or any) improvement.</li>
     *   <li>If no candidate exists at all, return a minimal legal fallback push + stay-in-place move.</li>
     * </ol>
     * </p>
     *
     * @param game the current game state
     * @param board the current board state
     * @return an {@link AiDecision} consisting of a push (or push-fixed bonus) and a move decision
     */
    public AiDecision calculateDefensiveMove(Game game, Board board) {
        Player aiPlayer = game.getCurrentPlayer();
        Coordinates aiPos = aiPlayer.getCurrentPosition();

        // Find ALL opponents that could win soon
        List<Player> dangerousOpponents = new ArrayList<>();
        for (Player opponent : game.getPlayers()) {
            if (opponent.getId().equals(aiPlayer.getId())) continue;
            if (opponent.getCurrentTarget() == null) {
                dangerousOpponents.add(opponent);
            }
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
            // absolute fallback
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

    /**
     * Value holder representing the best defensive candidate found during evaluation.
     * <p>
     * Contains the aggregated score, the selected push configuration (index, direction, rotations),
     * the chosen move target, and a {@code safe} flag indicating whether the candidate avoids
     * enabling an opponent win on the next turn.
     * </p>
     */
    private static class DefenseBest {
        final int score;
        final int pushIndex;
        final Direction pushDirection;
        final int rotations;
        final Coordinates moveTarget;
        final boolean safe; // true = does NOT allow opponent win next turn (after our push)

        /**
         * Creates an immutable snapshot of a defensive candidate.
         *
         * @param score the computed score of the candidate
         * @param pushIndex the chosen push index
         * @param pushDirection the chosen push direction
         * @param rotations the number of 90° clockwise rotations applied to the spare tile
         * @param moveTarget the selected move target after the push
         * @param safe true if no dangerous opponent can win on their next turn after this push
         */
        private DefenseBest(int score, int pushIndex, Direction pushDirection, int rotations, Coordinates moveTarget, boolean safe) {
            this.score = score;
            this.pushIndex = pushIndex;
            this.pushDirection = pushDirection;
            this.rotations = rotations;
            this.moveTarget = moveTarget;
            this.safe = safe;
        }
    }


    /**
     * Searches the best defensive candidate among the provided push indices.
     * <p>
     * For each candidate push and each spare-tile rotation (0..3), this method:
     * <ul>
     *   <li>Simulates post-push positions for the AI and for each dangerous opponent (coordinate shift with wrap-around).</li>
     *   <li>Rejects the candidate immediately if it opens a direct path from any dangerous opponent to their home.</li>
     *   <li>Penalizes candidates that still allow any dangerous opponent to win on their next turn (push + move).</li>
     *   <li>Applies a smaller secondary scoring component for AI progress towards its own objective (treasure or home),
     *       including selecting an unoccupied move target via {@link MoveTargetHelper}.</li>
     * </ul>
     * </p>
     *
     * <p>
     * Selection is deterministic: higher score wins; for equal score a {@code safe} candidate is preferred.
     * Before returning, a final guard ensures the move target is not occupied after the chosen push.
     * </p>
     *
     * @param game the current game state (used for occupancy checks and opponent iteration)
     * @param board the current board state (used for virtual-push pathfinding)
     * @param dangerousOpponents opponents considered as immediate threats
     * @param pushIndices indices to evaluate (standard valid or push-fixed valid indices)
     * @param isPushFixedMode indicates whether the indices originate from push-fixed evaluation (informational, no behavior change)
     * @return the best defensive candidate, or {@code null} if no legal candidate exists
     */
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

                    // Build rotated spare tile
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

                    // Threat evaluation (Worst-case over all dangerous opponents)
                    boolean opensDirectWin = false;
                    boolean allowsWinInOnePush = false;

                    for (Player opponent : dangerousOpponents) {
                        Coordinates oppPos = opponent.getCurrentPosition();
                        Coordinates oppHome = opponent.getHomePosition();

                        Coordinates oppAfterPush = boardSimulationHelper.calculatePositionAfterPush(
                                oppPos, pushIndex, pushDirection, board.getRows(), board.getCols()
                        );

                        // CHECK 1: "Direct" path exists after push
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
                        }
                    }

                    if (opensDirectWin) {
                        // NEVER choose a move that opens direct win
                        continue;
                    }

                    int defenseScore = 0;

                    // Huge penalty if any opponent can win next turn
                    if (allowsWinInOnePush) {
                        defenseScore -= 50_000;
                    } else {
                        defenseScore += 10_000; // reward "safe" candidates
                    }

                    // AI progress scoring (only secondary)
                    Treasure aiTarget = aiPlayer.getCurrentTarget();
                    Coordinates targetPosAfterPush = null;

                    if (aiTarget != null) {
                        // Treasure position before push
                        Coordinates treasurePos = boardSimulationHelper.findTreasurePosition(board, aiTarget);
                        if (treasurePos != null) {
                            // Treasure shifts with the board
                            targetPosAfterPush = boardSimulationHelper.calculatePositionAfterPush(
                                    treasurePos, pushIndex, pushDirection, board.getRows(), board.getCols()
                            );
                        }
                    } else {
                        // All treasures collected -> go home
                        targetPosAfterPush = aiPlayer.getHomePosition();
                    }


                    Coordinates moveTarget = aiPosAfterPush;

                    if (targetPosAfterPush != null) {
                        int distBefore = boardSimulationHelper.manhattanDistance(aiPos, targetPosAfterPush);
                        int distAfter = boardSimulationHelper.manhattanDistance(aiPosAfterPush, targetPosAfterPush);
                        if (distAfter < distBefore) defenseScore += 200; // small bonus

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

        if (moveTargetHelper.isPositionOccupiedAfterPush(game, bestMoveTarget, aiPlayer.getId(), bestPushIndex, bestPushDirection)) {
            log.debug("Defensive move target occupied after push -> fallback to aiPosAfterPush");
            bestMoveTarget = boardSimulationHelper.calculatePositionAfterPush(
                    aiPos, bestPushIndex, bestPushDirection, board.getRows(), board.getCols()
            );
        }

        return new DefenseBest(bestScore, bestPushIndex, bestPushDirection, bestRotations, bestMoveTarget, bestSafe);
    }

}