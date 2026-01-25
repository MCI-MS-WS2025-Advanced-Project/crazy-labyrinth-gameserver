package mci.dibse.crazylabyrinth.gameserver.application.ai;

import mci.dibse.crazylabyrinth.gameserver.application.model.AiDecision;
import mci.dibse.crazylabyrinth.gameserver.domain.model.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * Calculates offensive AI turns that prioritize progressing towards the current goal
 * (treasure while treasures remain, otherwise home).
 * <p>
 * The calculator evaluates all legal push + rotation combinations using virtual-push pathfinding
 * and selects the best-scoring candidate. If the goal is not directly reachable, it prefers moves
 * that reduce the distance to the goal and may opportunistically collect a bonus that lies "on the way".
 * </p>
 *
 * <p>
 * If the goal is not reachable with normal pushes, the calculator can additionally consider using
 * available bonuses (e.g., PUSH_FIXED, PUSH_TWICE, SWAP, BEAM) via {@link BonusUsageDecider}.
 * </p>
 *
 * <p>
 * All decisions are derived from the current {@link Game} state; this class does not mutate the game.
 * </p>
 */
@Component
public class OffensiveMoveCalculator {

    private final PathFindingService pathFindingService;
    private final BoardSimulationHelper boardSimulationHelper;
    private final BonusCalculator bonusCalculator;
    private final BonusUsageDecider bonusUsageDecider;
    private final MoveTargetHelper moveTargetHelper;

    private static final Logger log = LoggerFactory.getLogger(OffensiveMoveCalculator.class);

    private static final int PUSH_TWICE_TOP_K = 5;


    /**
     * Value holder representing a push candidate (push #1) for PUSH_TWICE evaluation.
     * <p>
     * Stores the candidate score and the associated push configuration (index, direction, spare-tile rotations).
     * </p>
     *
     * @param score heuristic score of the candidate (higher is better)
     * @param pushIndex push index (row/column depending on direction)
     * @param pushDirection push direction
     * @param rotations number of 90° clockwise rotations applied to the spare tile
     */
    private record PushCandidate(int score, int pushIndex, Direction pushDirection, int rotations) {}


    /**
     * Creates an {@code OffensiveMoveCalculator} with required helper components.
     * <p>
     * Internally, a {@link PathFindingService} is used to evaluate reachability under virtual pushes.
     * </p>
     *
     * @param boardSimulationHelper helper for board-related calculations (valid indices, rotations, coordinate shift, distances)
     * @param bonusCalculator helper for opportunistic bonus pickup target selection
     * @param bonusUsageDecider helper for deciding whether a bonus enables a direct goal/treasure move
     * @param moveTargetHelper helper for occupancy checks and choosing an unoccupied move target
     */
    public OffensiveMoveCalculator(BoardSimulationHelper boardSimulationHelper, BonusCalculator bonusCalculator, BonusUsageDecider bonusUsageDecider, MoveTargetHelper moveTargetHelper) {
        this.pathFindingService = new PathFindingService();
        this.boardSimulationHelper = boardSimulationHelper;
        this.bonusCalculator = bonusCalculator;
        this.bonusUsageDecider = bonusUsageDecider;
        this.moveTargetHelper = moveTargetHelper;
    }



    /**
     * Calculates an offensive turn to reach the player's home position (endgame: no treasures left).
     * <p>
     * Priority order:
     * <ol>
     *   <li>If BEAM is available, beam directly to home (immediate win).</li>
     *   <li>If PUSH_FIXED is available, try to make home directly reachable after a single push.</li>
     *   <li>If SWAP is available, try to enable occupying home via swapping.</li>
     *   <li>Otherwise, evaluate all legal push + rotation combinations and choose the best one
     *       based on direct reachability or distance reduction.</li>
     *   <li>If home is not reachable, optionally try PUSH_TWICE (top-k push#1 candidates).</li>
     *   <li>If still not reachable, optionally collect a bonus after the chosen push if it lies “on the way”.</li>
     * </ol>
     * </p>
     *
     * @param game the current game state
     * @param player the AI player
     * @param currentPos the player's current position (pre-push)
     * @return an {@link AiDecision} consisting of push (or bonus action) and move decision
     */
    public AiDecision calculateMoveToHome(Game game, Player player, Coordinates currentPos) {
        Coordinates homePosition = player.getHomePosition();
        Board board = game.getBoard();

        // use beam bonus if possible and win
        if (player.getAvailableBonuses().contains(BonusType.BEAM)) {
            log.info("Bot used Beam to win!");
            Coordinates home = player.getHomePosition();
            return new AiDecision(
                    AiDecision.BonusDecision.beam(home),
                    new AiDecision.MoveDecision(home)
            );
        }

        // use push fixed bonus if direct win is possible
        if (player.getAvailableBonuses().contains(BonusType.PUSH_FIXED)) {
            AiDecision pushFixedTurn = bonusUsageDecider.tryUsePushFixedForDirectGoal(
                    game, player, currentPos, homePosition
            );
            if (pushFixedTurn != null) {
                log.info("Bot used PushFixed to win!");
                return pushFixedTurn;
            }
        }

        // use swap bonus if direct win is possible
        if(player.getAvailableBonuses().contains(BonusType.SWAP)) {
            AiDecision swapTurn = bonusUsageDecider.tryUseSwapIfItEnablesGoal(game, player, homePosition);
            if (swapTurn != null) {
                log.info("Bot used Swap to win!");
                return swapTurn;
            }
        }

        int bestScore = Integer.MIN_VALUE;
        int bestPushIndex = 1;
        Direction bestPushDirection = Direction.DOWN;
        int bestRotations = 0;

        Coordinates bestPosAfterPush = currentPos;
        Coordinates bestHomeAfterPush = homePosition;
        List<Coordinates> bestPath = Collections.emptyList();

        List<Integer> validIndices = boardSimulationHelper.getValidPushIndices(board);
        Direction[] directions = {Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT};

        boolean bestPushMovesAI = false;

        boolean canConsiderPushTwice = player.getAvailableBonuses().contains(BonusType.PUSH_TWICE);
        List<PushCandidate> push1CandidatesForPushTwice = canConsiderPushTwice ? new ArrayList<>() : Collections.emptyList();


        for (int pushIndex : validIndices) {
            for (Direction pushDirection : directions) {

                if (!board.canShift(pushIndex, pushDirection)) continue;
                if (boardSimulationHelper.isReversePush(board, pushIndex, pushDirection)) continue;

                for (int rotations = 0; rotations < 4; rotations++) {

                    List<Direction> rotatedEntrances = boardSimulationHelper.calculateRotatedEntrances(
                            board.getSpareTile().getEntrances(),
                            rotations
                    );

                    Coordinates newPlayerPos = boardSimulationHelper.calculatePositionAfterPush(
                            currentPos, pushIndex, pushDirection, board.getRows(), board.getCols()
                    );

                    boolean pushMovesAI = !newPlayerPos.equals(currentPos);

                    // Path to home after this virtual push
                    List<Coordinates> path = pathFindingService.findPathAfterVirtualPush(
                            board,
                            pushIndex, pushDirection, rotatedEntrances,
                            newPlayerPos, homePosition
                    );

                    boolean homeReachable = path != null && !path.isEmpty() && path.contains(homePosition);

                    int score;
                    if (homeReachable) {
                        int len = path.size() - 1;                 // steps
                        score = 1_000_000 - len * 100;             // dominates everything
                    } else {
                        int dist = boardSimulationHelper.manhattanDistance(newPlayerPos, homePosition);
                        score = 10_000 - dist * 100;
                        if (pushMovesAI) score += 50;              // break ties, avoid “stuck”

                        if (canConsiderPushTwice) push1CandidatesForPushTwice.add(new PushCandidate(score, pushIndex, pushDirection, rotations));

                    }

                    boolean shouldUpdate = false;

                    if (score > bestScore) {
                        shouldUpdate = true;
                    } else if (score == bestScore) {
                        // Tie-breaker: prefer pushes that move the AI
                        if (pushMovesAI && !bestPushMovesAI) {
                            shouldUpdate = true;
                        }
                    }

                    if (shouldUpdate) {
                        bestScore = score;
                        bestPushIndex = pushIndex;
                        bestPushDirection = pushDirection;
                        bestRotations = rotations;
                        bestPushMovesAI = pushMovesAI;

                        bestPosAfterPush = newPlayerPos;
                        bestPath = (path != null) ? path : Collections.emptyList();
                    }
                }
            }
        }

        // Decide move target:
        Coordinates bestMoveTarget = currentPos;

        boolean havePath = bestPath != null && !bestPath.isEmpty() && bestPath.contains(homePosition);
        if (havePath) {
            Coordinates aiPosAfterPush = boardSimulationHelper.calculatePositionAfterPush(
                    currentPos,
                    bestPushIndex,
                    bestPushDirection,
                    board.getRows(),
                    board.getCols()
            );

            bestMoveTarget = moveTargetHelper.findBestUnoccupiedPositionAfterPush(
                    game,
                    bestPath,
                    homePosition,
                    player.getId(),
                    bestPushIndex,
                    bestPushDirection,
                    aiPosAfterPush
            );
        } else {

            // Use push twice if it is better than push1
            if (canConsiderPushTwice && !push1CandidatesForPushTwice.isEmpty()) {

                push1CandidatesForPushTwice.sort((a, b) -> {
                    int c = Integer.compare(b.score(), a.score());
                    if (c != 0) return c;
                    c = Integer.compare(a.rotations(), b.rotations());
                    if (c != 0) return c;
                    return Integer.compare(a.pushIndex(), b.pushIndex());
                });

                int k = Math.min(PUSH_TWICE_TOP_K, push1CandidatesForPushTwice.size());

                for (int i = 0; i < k; i++) {
                    PushCandidate cand = push1CandidatesForPushTwice.get(i);

                    AiDecision pushTwiceTurn = bonusUsageDecider.tryUsePushTwiceForDirectGoalAfterPlannedPush(
                            game,
                            player,
                            currentPos,
                            homePosition,
                            cand.pushIndex(),
                            cand.pushDirection(),
                            cand.rotations(),
                            /*goalReachableAfterPlannedPush1*/ false
                    );

                    if (pushTwiceTurn != null) return pushTwiceTurn;
                }
            }

            // Try to collect bonus, if home is not possible and bonus is on path
            List<Coordinates> bonusPositions = boardSimulationHelper.findBonusPositions(board);

            List<Direction> bestRotatedEntrances = boardSimulationHelper.calculateRotatedEntrances(
                    board.getSpareTile().getEntrances(),
                    bestRotations
            );

            Coordinates bonusMoveTarget = bonusCalculator.chooseBonusMoveTargetAfterChosenPush(
                    game, board, player, bonusPositions,
                    bestPushIndex, bestPushDirection, bestRotatedEntrances,
                    bestPosAfterPush, homePosition
            );

            if (bonusMoveTarget != null) {
                log.info("Home not possible: Bot collects bonus which is on the way!");
                bestMoveTarget = bonusMoveTarget;
            } else {
                bestMoveTarget = bestPosAfterPush;
            }
        }

        return new AiDecision(
                new AiDecision.PushDecision(bestPushIndex, bestPushDirection, bestRotations),
                new AiDecision.MoveDecision(bestMoveTarget)
        );
    }


    /**
     * Calculates an offensive turn when the current treasure is located on the spare tile.
     * <p>
     * Since the treasure will enter the board at the insertion point of the push, this method
     * evaluates all legal push indices/directions and spare-tile rotations. The goal position after the push
     * is the insertion-point coordinate for the chosen push.
     * </p>
     *
     * <p>
     * If the treasure position is reachable after the virtual push, shorter paths are preferred.
     * Otherwise, the method prefers outcomes that minimize distance to the insertion point and
     * slightly prefers pushes that move the AI (tie-break).
     * </p>
     *
     * @param game the current game state (used for occupancy checks)
     * @param board the current board state
     * @param currentPlayer the AI player
     * @param playerPosition the AI's current position (pre-push)
     * @return the chosen {@link AiDecision} (push + move)
     */
    public AiDecision calculateMoveTreasureOnSpareTile(
            Game game,
            Board board,
            Player currentPlayer,
            Coordinates playerPosition) {

        List<Integer> validIndices = boardSimulationHelper.getValidPushIndices(board);
        Direction[] directions = {Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT};

        int bestScore = Integer.MIN_VALUE;
        int bestPushIndex = 1;
        Direction bestPushDirection = Direction.DOWN;
        int bestRotations = 0;

        Coordinates bestTreasurePosAfterPush = null;
        List<Coordinates> bestPath = null;

        Coordinates bestAiPosAfterPush = playerPosition;

        for (int pushIndex : validIndices) {
            for (Direction pushDirection : directions) {

                if (!board.canShift(pushIndex, pushDirection)) continue;
                if (boardSimulationHelper.isReversePush(board, pushIndex, pushDirection)) continue;

                for (int rotations = 0; rotations < 4; rotations++) {

                    List<Direction> rotatedEntrances = boardSimulationHelper.calculateRotatedEntrances(
                            board.getSpareTile().getEntrances(),
                            rotations
                    );

                    Coordinates treasurePosAfterPush = insertionPointCoordinates(
                            board, pushIndex, pushDirection
                    );

                    Coordinates newPlayerPos = boardSimulationHelper.calculatePositionAfterPush(
                            playerPosition, pushIndex, pushDirection, board.getRows(), board.getCols()
                    );

                    List<Coordinates> path = pathFindingService.findPathAfterVirtualPush(
                            board,
                            pushIndex,
                            pushDirection,
                            rotatedEntrances,
                            newPlayerPos,
                            treasurePosAfterPush
                    );

                    boolean treasureReachable = path != null && !path.isEmpty() && path.contains(treasurePosAfterPush);
                    int pathLen = treasureReachable ? (path.size() - 1) : Integer.MAX_VALUE;

                    int score;
                    if (treasureReachable) {
                        score = 1_000_000 - pathLen * 100;
                    } else {
                        int dist = boardSimulationHelper.manhattanDistance(newPlayerPos, treasurePosAfterPush);
                        score = 10_000 - dist * 100;
                        if (!newPlayerPos.equals(playerPosition)) score += 50;
                    }

                    if (score > bestScore) {
                        bestScore = score;
                        bestPushIndex = pushIndex;
                        bestPushDirection = pushDirection;
                        bestRotations = rotations;
                        bestTreasurePosAfterPush = treasurePosAfterPush;
                        bestPath = (path != null) ? path : Collections.emptyList();
                        bestAiPosAfterPush = newPlayerPos;
                    }
                }
            }
        }

        Coordinates moveTarget = playerPosition;
        if (bestTreasurePosAfterPush != null && bestPath != null && !bestPath.isEmpty()
                && bestPath.contains(bestTreasurePosAfterPush)) {

            if (!moveTargetHelper.isPositionOccupiedAfterPush(game, bestTreasurePosAfterPush, currentPlayer.getId(),
                    bestPushIndex, bestPushDirection)) {
                moveTarget = bestTreasurePosAfterPush;
            } else {
                moveTarget = moveTargetHelper.findBestUnoccupiedPositionAfterPush(
                        game, bestPath, bestTreasurePosAfterPush, currentPlayer.getId(),
                        bestPushIndex, bestPushDirection, bestAiPosAfterPush
                );
            }
        }

        return new AiDecision(
                new AiDecision.PushDecision(bestPushIndex, bestPushDirection, bestRotations),
                new AiDecision.MoveDecision(moveTarget)
        );
    }


    /**
     * Calculates the best offensive turn towards the given treasure position.
     * <p>
     * The method evaluates all legal push indices/directions and spare-tile rotations, uses virtual-push
     * pathfinding to check whether the treasure is reachable after the push, and selects the best candidate.
     * If reachable, the score is dominated by shortest path length. If not reachable, the method prefers
     * moves that reduce the distance to the treasure and slightly prefers pushes that move the AI.
     * </p>
     *
     * <p>
     * If the treasure is not reachable using normal pushes, the method attempts to use bonuses in this order:
     * PUSH_FIXED → PUSH_TWICE (top-k push#1 candidates) → SWAP → BEAM.
     * </p>
     *
     * <p>
     * If the chosen best push does not allow reaching the treasure, the method will still choose a move target
     * that gets closer and may opportunistically select a reachable bonus target after the chosen push
     * if the bonus lies "on the way".
     * </p>
     *
     * @param game the current game state
     * @param board the current board state
     * @param currentPlayer the AI player
     * @param playerPosition the current player position (pre-push)
     * @param treasurePosition the current treasure position (pre-push)
     * @return the best offensive {@link AiDecision}
     */
    public AiDecision calculateOffensiveMove(
            Game game,
            Board board,
            Player currentPlayer,
            Coordinates playerPosition,
            Coordinates treasurePosition) {

        int bestScore = Integer.MIN_VALUE;
        int bestPushIndex = 1;
        Direction bestPushDirection = Direction.DOWN;
        int bestRotations = 0;

        Coordinates bestMoveTarget = playerPosition;
        List<Coordinates> bestPath = Collections.emptyList();
        Coordinates bestTreasurePosAfterPush = treasurePosition;


        List<Direction> bestRotatedEntrances = null;
        Coordinates bestAiPosAfterPush = playerPosition;

        boolean bestTreasureReachable = false;
        int bestPathLen = Integer.MAX_VALUE;
        boolean bestPushMovesAI = false;

        List<Coordinates> bonusPositions = boardSimulationHelper.findBonusPositions(board);

        List<Integer> validIndices = boardSimulationHelper.getValidPushIndices(board);
        Direction[] directions = {Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT};

        boolean canConsiderPushTwice = currentPlayer.getAvailableBonuses().contains(BonusType.PUSH_TWICE);
        List<PushCandidate> push1CandidatesForPushTwice = canConsiderPushTwice ? new ArrayList<>() : Collections.emptyList();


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
                            playerPosition,
                            pushIndex,
                            pushDirection,
                            board.getRows(),
                            board.getCols()
                    );

                    boolean pushMovesAI = !newPlayerPos.equals(playerPosition);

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

                    boolean treasureReachable =
                            path != null && !path.isEmpty() && path.contains(treasurePosAfterPush);

                    int pathLen = treasureReachable ? (path.size() - 1) : Integer.MAX_VALUE;


                    int score;
                    if (treasureReachable) {
                        score = 1_000_000 - pathLen * 100; // reach treasure most important, shorter path better
                    } else {
                        int dist = boardSimulationHelper.manhattanDistance(newPlayerPos, treasurePosAfterPush);
                        score = 10_000 - dist * 100; // treasure not in reach, try get closer

                        if (pushMovesAI) score += 50; // small bonus if push at least moves AI

                        if (canConsiderPushTwice) push1CandidatesForPushTwice.add(new PushCandidate(score, pushIndex, pushDirection, rotations));
                    }

                    boolean shouldUpdate = false;

                    if (score > bestScore) {
                        shouldUpdate = true;
                    }
                    else if (score == bestScore) {

                        // 1) safety: reachable better than not reachable
                        if (treasureReachable && !bestTreasureReachable) {
                            shouldUpdate = true;
                        }
                        else if (treasureReachable == bestTreasureReachable) {

                            // 2) if reachable: shortest path
                            if (treasureReachable && pathLen < bestPathLen) {
                                shouldUpdate = true;
                            }
                            // 3) not reachable: AI is moved is better
                            else if (!treasureReachable && pushMovesAI && !bestPushMovesAI) {
                                shouldUpdate = true;
                            }
                            // 4-6 not reachable, AI not moves
                            else if (!treasureReachable && !pushMovesAI && !bestPushMovesAI) {

                                int axisThis = (pushDirection == Direction.LEFT || pushDirection == Direction.RIGHT)
                                        ? playerPosition.row()
                                        : playerPosition.column();
                                int distThis = Math.abs(pushIndex - axisThis);

                                int axisBest = (bestPushDirection == Direction.LEFT || bestPushDirection == Direction.RIGHT)
                                        ? playerPosition.row()
                                        : playerPosition.column();
                                int distBest = Math.abs(bestPushIndex - axisBest);

                                // 4) closer index to player
                                if (distThis < distBest) {
                                    shouldUpdate = true;
                                }
                                // 5) fewer rotations
                                else if (distThis == distBest && rotations < bestRotations) {
                                    shouldUpdate = true;
                                }
                                // 6) smaller index
                                else if (distThis == distBest && rotations == bestRotations && pushIndex < bestPushIndex) {
                                    shouldUpdate = true;
                                }
                            }
                        }
                    }

                    if (shouldUpdate) {
                        bestScore = score;
                        bestPushIndex = pushIndex;
                        bestPushDirection = pushDirection;
                        bestRotations = rotations;
                        bestRotatedEntrances = rotatedEntrances;

                        bestPath = (path != null) ? path : Collections.emptyList();
                        bestTreasurePosAfterPush = treasurePosAfterPush;

                        bestTreasureReachable = treasureReachable;
                        bestPathLen = pathLen;
                        bestPushMovesAI = pushMovesAI;
                        bestAiPosAfterPush = newPlayerPos;
                    }
                }
            }
        }

        // Treasure not reachable, try bonus
        if (!bestTreasureReachable) {

            // 1) use push fixed if treasure is reachable after
            AiDecision pushFixedTurn = bonusUsageDecider.tryUsePushFixedForDirectGoal(
                    game, currentPlayer, playerPosition, treasurePosition
            );

            if (pushFixedTurn != null) return pushFixedTurn;

            // 2) use push twice if it is a better move
            if (!bestTreasureReachable && canConsiderPushTwice && !push1CandidatesForPushTwice.isEmpty()) {

                push1CandidatesForPushTwice.sort((a, b) -> {
                    int c = Integer.compare(b.score(), a.score());
                    if (c != 0) return c;
                    c = Integer.compare(a.rotations(), b.rotations());
                    if (c != 0) return c;
                    return Integer.compare(a.pushIndex(), b.pushIndex());
                });

                int k = Math.min(PUSH_TWICE_TOP_K, push1CandidatesForPushTwice.size());

                for (int i = 0; i < k; i++) {
                    PushCandidate cand = push1CandidatesForPushTwice.get(i);

                    AiDecision pushTwiceTurn = bonusUsageDecider.tryUsePushTwiceForDirectGoalAfterPlannedPush(
                            game,
                            currentPlayer,
                            playerPosition,
                            treasurePosition,
                            cand.pushIndex(),
                            cand.pushDirection(),
                            cand.rotations(),
                            /*goalReachableAfterPlannedPush1*/ false
                    );

                    if (pushTwiceTurn != null) return pushTwiceTurn;
                }
            }

            // 3) use swap if treasure is reachable after
            AiDecision swapTurn = bonusUsageDecider.tryUseSwapIfItEnablesGoal(game, currentPlayer, treasurePosition);
            if (swapTurn != null) return swapTurn;

            // 4) use beam to get to treasure
            AiDecision beamTurn = bonusUsageDecider.tryUseBeamForDirectTreasure(game, board, currentPlayer, treasurePosition);
            if (beamTurn != null) return beamTurn;
        }

        // Safety
        if (bestRotatedEntrances == null) {
            bestRotatedEntrances = boardSimulationHelper.calculateRotatedEntrances(
                    board.getSpareTile().getEntrances(), bestRotations
            );
        }

        // MOVE TARGET
        if (bestTreasureReachable) {

            if (!moveTargetHelper.isPositionOccupiedAfterPush(game, bestTreasurePosAfterPush, currentPlayer.getId(),
                    bestPushIndex, bestPushDirection)) {
                bestMoveTarget = bestTreasurePosAfterPush;
                log.info("Treasure is reachable: Bot collects treasure!");
            } else {
                bestMoveTarget = moveTargetHelper.findBestUnoccupiedPositionAfterPush(
                        game,
                        bestPath,
                        bestTreasurePosAfterPush,
                        currentPlayer.getId(),
                        bestPushIndex,
                        bestPushDirection,
                        bestAiPosAfterPush
                );
                log.info("Treasure position is occupied: Bot moves to best unoccupied position!");
            }

        } else {
            Coordinates closestToTreasure = findClosestReachableToTreasureAfterVirtualPush(
                    board,
                    bestPushIndex,
                    bestPushDirection,
                    bestRotatedEntrances,
                    bestAiPosAfterPush,
                    bestTreasurePosAfterPush
            );

            if (closestToTreasure == null) {
                closestToTreasure = bestAiPosAfterPush;
            }

            if (!moveTargetHelper.isPositionOccupiedAfterPush(game, closestToTreasure, currentPlayer.getId(),
                    bestPushIndex, bestPushDirection)) {

                bestMoveTarget = closestToTreasure;

            } else {
                bestMoveTarget = moveTargetHelper.findBestUnoccupiedPositionAfterPush(
                        game,
                        bestPath,
                        closestToTreasure,
                        currentPlayer.getId(),
                        bestPushIndex,
                        bestPushDirection,
                        bestAiPosAfterPush
                );
            }

            if (bestPath == null || bestPath.isEmpty()) {
                bestMoveTarget = bestAiPosAfterPush;
            }

            Coordinates bonusMoveTarget = bonusCalculator.chooseBonusMoveTargetAfterChosenPush(
                    game, board, currentPlayer, bonusPositions,
                    bestPushIndex, bestPushDirection, bestRotatedEntrances,
                    bestAiPosAfterPush, bestTreasurePosAfterPush
            );


            if (bonusMoveTarget != null) {
                bestMoveTarget = bonusMoveTarget;
                log.info("Treasure not reachable: Bot collects bonus!");
            }

            log.info("Treasure not reachable: Bot tries to get closer!");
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
     * Selects the best movement target without performing any push.
     * <p>
     * If {@code goalPosition} is reachable from {@code playerPosition} on the current board, the goal is chosen
     * unless it is occupied, in which case an alternative unoccupied position along the path is selected.
     * If the goal is not reachable, the method returns the closest reachable coordinate (by Manhattan distance)
     * to the goal.
     * </p>
     *
     * @param game the current game state (used for occupancy checks)
     * @param board the current board state (used for pathfinding)
     * @param currentPlayer the player for whom the target is selected
     * @param playerPosition current position
     * @param goalPosition intended goal position
     * @return the chosen move target (never {@code null} if inputs are non-null)
     */
    public Coordinates calculateBestMoveWithoutPush(
            Game game,
            Board board,
            Player currentPlayer,
            Coordinates playerPosition,
            Coordinates goalPosition
    ) {
        if (game == null || board == null || currentPlayer == null) return playerPosition;
        if (playerPosition == null) return null;
        if (goalPosition == null) return playerPosition;

        // 1) Path to goal
        List<Coordinates> pathToGoal = pathFindingService.findPath(board, playerPosition, goalPosition);
        boolean goalReachable = pathToGoal != null && !pathToGoal.isEmpty() && pathToGoal.contains(goalPosition);

        Coordinates bestMoveTarget;

        if (goalReachable) {
            // Goal reachable: go directly if not occupied, otherwise best unoccupied along the path
            if (!moveTargetHelper.isPositionOccupied(game, goalPosition, currentPlayer.getId())) {
                bestMoveTarget = goalPosition;
            } else {
                bestMoveTarget = findBestUnoccupiedPositionOnPath(
                        game, pathToGoal, goalPosition, currentPlayer.getId(), playerPosition
                );
            }
        } else {
            // Goal not reachable: try to get closer
            Coordinates closestToGoal = findClosestReachableToTarget(board, playerPosition, goalPosition);
            if (closestToGoal == null) closestToGoal = playerPosition;

            if (!moveTargetHelper.isPositionOccupied(game, closestToGoal, currentPlayer.getId())) {
                bestMoveTarget = closestToGoal;
            } else {
                bestMoveTarget = findBestUnoccupiedPositionOnPath(
                        game,
                        (pathToGoal != null ? pathToGoal : Collections.emptyList()),
                        closestToGoal,
                        currentPlayer.getId(),
                        playerPosition
                );
            }

            if (pathToGoal == null || pathToGoal.isEmpty()) {
                bestMoveTarget = playerPosition;
            }
        }

        // 2) Collect Bonus
        List<Coordinates> bonusPositions = boardSimulationHelper.findBonusPositions(board);
        Coordinates bonusMoveTarget = bonusCalculator.chooseBonusMoveTargetWithoutPush(
                game, board, currentPlayer, bonusPositions, playerPosition, goalPosition
        );

        if (bonusMoveTarget != null) {
            bestMoveTarget = bonusMoveTarget;
        }

        return bestMoveTarget;
    }

    /**
     * Returns the farthest unoccupied coordinate on a given path.
     * <p>
     * If {@code preferredTarget} is unoccupied, it is returned. Otherwise, the path is scanned backwards
     * to find the farthest coordinate that is not occupied by another player. If none is found, {@code fallback}
     * is returned.
     * </p>
     *
     * @param game the current game state (used for occupancy checks)
     * @param path the path to scan
     * @param preferredTarget the intended final target on the path
     * @param myPlayerId the current player id (excluded from occupancy checks)
     * @param fallback coordinate to return if no unoccupied coordinate exists
     * @return the best unoccupied coordinate along the path, or {@code fallback}
     */
    private Coordinates findBestUnoccupiedPositionOnPath(
            Game game,
            List<Coordinates> path,
            Coordinates preferredTarget,
            String myPlayerId,
            Coordinates fallback
    ) {
        if (path == null || path.isEmpty()) return fallback;

        // Prefer furthest progress
        for (int i = path.size() - 1; i >= 0; i--) {
            Coordinates c = path.get(i);
            if (c == null) continue;
            if (!moveTargetHelper.isPositionOccupied(game, c, myPlayerId)) {
                return c;
            }
        }
        return fallback;
    }

    /**
     * Finds the reachable coordinate that is closest to the goal (by Manhattan distance).
     * <p>
     * Uses standard pathfinding from {@code start} to enumerate reachable coordinates and returns the one
     * minimizing {@code manhattanDistance(reachable, goal)}. If no reachable set exists, {@code start} is returned.
     * </p>
     *
     * @param board the current board state
     * @param start start coordinate
     * @param goal goal coordinate
     * @return the reachable coordinate closest to {@code goal}
     */
    private Coordinates findClosestReachableToTarget(Board board, Coordinates start, Coordinates goal) {
        Coordinates best = null;
        int bestDist = Integer.MAX_VALUE;
        int bestPathLen = Integer.MAX_VALUE;

        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {
                Coordinates candidate = new Coordinates(r, c);

                List<Coordinates> path = pathFindingService.findPath(board, start, candidate);
                boolean reachable = path != null && !path.isEmpty() && path.contains(candidate);
                if (!reachable) continue;

                int dist = boardSimulationHelper.manhattanDistance(candidate, goal);
                int len = path.size() - 1;

                if (dist < bestDist || (dist == bestDist && len < bestPathLen)) {
                    bestDist = dist;
                    bestPathLen = len;
                    best = candidate;
                }
            }
        }
        return best;
    }


    /**
     * Finds the reachable coordinate that is closest to the treasure after a virtual push.
     * <p>
     * Performs virtual-push reachability starting from {@code from} using the provided push configuration
     * (index, direction, rotated spare-tile entrances) and returns the reachable coordinate with minimal
     * Manhattan distance to {@code treasure}. If reachability cannot be computed, {@code from} is returned.
     * </p>
     *
     * @param board the current board state
     * @param pushIndex the virtual push index
     * @param pushDirection the virtual push direction
     * @param rotatedEntrances the spare-tile entrances after rotation for the virtual push
     * @param from the start coordinate after applying the virtual push to the player
     * @param treasure the treasure coordinate after applying the virtual push mapping
     * @return the reachable coordinate closest to the treasure (or {@code from} as fallback)
     */
    private Coordinates findClosestReachableToTreasureAfterVirtualPush(
            Board board,
            int pushIndex,
            Direction pushDirection,
            List<Direction> rotatedEntrances,
            Coordinates from,
            Coordinates treasure
    ) {
        Set<Coordinates> reachable = pathFindingService.getReachablePositionsAfterVirtualPush(
                board, pushIndex, pushDirection, rotatedEntrances, from
        );

        Coordinates best = from;
        int bestDist = boardSimulationHelper.manhattanDistance(from, treasure);

        for (Coordinates c : reachable) {
            int d = boardSimulationHelper.manhattanDistance(c, treasure);
            if (d < bestDist) {
                bestDist = d;
                best = c;
            }
        }

        return best;
    }


    /**
     * Checks whether the given treasure is currently located on the spare tile.
     *
     * @param board the current board
     * @param targetTreasure the treasure to check
     * @return {@code true} if the spare tile contains {@code targetTreasure}, otherwise {@code false}
     */
    public boolean isTreasureOnSpareTile(Board board, Treasure targetTreasure) {
        if (targetTreasure == null) return false;
        Tile spare = board.getSpareTile();
        return spare != null && spare.getTreasure() == targetTreasure;
    }


    /**
     * Returns the insertion-point coordinate for a push operation.
     * <p>
     * The insertion point is the coordinate where the spare tile enters the board, depending on the
     * push direction and index.
     * </p>
     *
     * @param board the board (used for row/column bounds)
     * @param pushIndex the push index (row or column)
     * @param dir the push direction
     * @return the coordinate of the insertion point for the spare tile
     */
    private Coordinates insertionPointCoordinates(Board board, int pushIndex, Direction dir) {
        int rows = board.getRows();
        int cols = board.getCols();

        switch (dir) {
            case RIGHT: return new Coordinates(pushIndex, 0);
            case LEFT:  return new Coordinates(pushIndex, cols - 1);
            case DOWN:  return new Coordinates(0, pushIndex);
            case UP:    return new Coordinates(rows - 1, pushIndex);
        }
        return new Coordinates(0, 0);
    }
}

