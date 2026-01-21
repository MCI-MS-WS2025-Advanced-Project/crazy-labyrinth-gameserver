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

// TODO: JAVADOC
@Component
public class OffensiveMoveCalculator {

    private final PathFindingService pathFindingService;
    private final BoardSimulationHelper boardSimulationHelper;
    private final BonusCalculator bonusCalculator;
    private final BonusUsageDecider bonusUsageDecider;
    private final MoveTargetHelper moveTargetHelper;

    private static final Logger log = LoggerFactory.getLogger(OffensiveMoveCalculator.class);

    public OffensiveMoveCalculator(BoardSimulationHelper boardSimulationHelper, BonusCalculator bonusCalculator, BonusUsageDecider bonusUsageDecider, MoveTargetHelper moveTargetHelper) {
        this.pathFindingService = new PathFindingService();
        this.boardSimulationHelper = boardSimulationHelper;
        this.bonusCalculator = bonusCalculator;
        this.bonusUsageDecider = bonusUsageDecider;
        this.moveTargetHelper = moveTargetHelper;

    }

    // TODO: JAVADOC richtig
    /**
     * Calculates offensive move when no treasures are left (return home).
     */
    public AiDecision calculateMoveToHome(Game game, Player player, Coordinates currentPos) {
        Coordinates homePosition = player.getHomePosition();
        Board board = game.getBoard();

        // use beam bonus if possible and win
        if (player.getAvailableBonuses().contains(BonusType.BEAM)) {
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
                log.warn("USED PUSH_FIXED TO GET HOME!");
                return pushFixedTurn;
            }
        }

        // use swap bonus if direct win is possible
        if(player.getAvailableBonuses().contains(BonusType.SWAP)) {
            AiDecision swapTurn = bonusUsageDecider.tryUseSwapIfItEnablesGoal(game, player, homePosition);
            if (swapTurn != null) {
                log.warn("USED SWAP TO GET HOME!");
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

            // Use push twice if home is reachable after
            boolean homeReachable = bestPath != null && !bestPath.isEmpty() && bestPath.contains(homePosition);

            if (!homeReachable && player.getAvailableBonuses().contains(BonusType.PUSH_TWICE)) {
                AiDecision pushTwiceTurn = bonusUsageDecider.tryUsePushTwiceForDirectGoalAfterPlannedPush(
                        game,
                        player,
                        currentPos,
                        homePosition,
                        bestPushIndex,
                        bestPushDirection,
                        bestRotations,
                        /*goalReachableAfterPlannedPush1*/ false
                );
                if (pushTwiceTurn != null) return pushTwiceTurn;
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
                log.warn("Home not possible: Bot collects bonus which is on the way!");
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


    // TODO JAVADOC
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


    // TODO: JAVADOC Anpassen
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
                    }

                    boolean shouldUpdate = false;

                    if (score > bestScore) {
                        shouldUpdate = true;
                    } else if (score == bestScore) {

                        // 1) safety: reachable better than not reachable
                        if (treasureReachable && !bestTreasureReachable) {
                            shouldUpdate = true;
                        } else if (treasureReachable == bestTreasureReachable) {

                            // 2) if reachable: shortest path
                            if (treasureReachable && pathLen < bestPathLen) {
                                shouldUpdate = true;
                            }

                            // 3) not reachable: AI is moved is better
                            else if (!treasureReachable && pushMovesAI && !bestPushMovesAI) {
                                shouldUpdate = true;
                            }

                            // 4) not reachable and AI not moved: use the one with less rotations
                            else if (rotations < bestRotations) {
                                shouldUpdate = true;
                            }

                            // 5) not reachable, AI not moved, same rotations: use the one with smaller index
                            else if (pushIndex < bestPushIndex) {
                                shouldUpdate = true;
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

            // 2) use push twice if treasure is reachable after
            if (!bestTreasureReachable && currentPlayer.getAvailableBonuses().contains(BonusType.PUSH_TWICE)) {
                AiDecision pushTwiceTurn = bonusUsageDecider.tryUsePushTwiceForDirectGoalAfterPlannedPush(
                        game,
                        currentPlayer,
                        playerPosition,
                        treasurePosition,
                        bestPushIndex,
                        bestPushDirection,
                        bestRotations,
                        /*goalReachableAfterPlannedPush1*/ false
                );
                if (pushTwiceTurn != null) return pushTwiceTurn;
            }

            // 3) use swap if treasure is reachable after
            AiDecision swapTurn = bonusUsageDecider.tryUseSwapIfItEnablesGoal(game, currentPlayer, treasurePosition);
            if (swapTurn != null) return swapTurn;

            // 4) use beam to get to treasure
            AiDecision beamTurn = bonusUsageDecider.tryUseBeamForDirectTreasure(game, currentPlayer, treasurePosition);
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
                log.warn("Treasure is reachable: Bot collects treasure!");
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
                log.warn("Treasure position is occupied: Bot moves to best unoccupied position!");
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
                log.warn("Treasure not reachable: Bot collects bonus!");
            }

            log.warn("Treasure not reachable: Bot tries to get closer!");
        }

            AiDecision.PushDecision pushDecision = new AiDecision.PushDecision(
                    bestPushIndex,
                    bestPushDirection,
                    bestRotations
            );

            AiDecision.MoveDecision moveDecision = new AiDecision.MoveDecision(bestMoveTarget);

            return new AiDecision(pushDecision, moveDecision);
    }



    // TODO: JAVADOC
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

    // TODO JAVADOC
    public boolean isTreasureOnSpareTile(Board board, Treasure targetTreasure) {
        if (targetTreasure == null) return false;
        Tile spare = board.getSpareTile();
        return spare != null && spare.getTreasure() == targetTreasure;
    }

    //TODO JAVADOC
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

