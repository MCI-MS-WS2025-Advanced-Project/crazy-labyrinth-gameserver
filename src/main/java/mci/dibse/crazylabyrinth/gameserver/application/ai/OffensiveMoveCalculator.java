package mci.dibse.crazylabyrinth.gameserver.application.ai;

import mci.dibse.crazylabyrinth.gameserver.application.model.AiDecision;
import mci.dibse.crazylabyrinth.gameserver.domain.model.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;
import org.springframework.stereotype.Component;

import java.util.*;

// TODO: JAVADOC
@Component
public class OffensiveMoveCalculator {

    private final PathFindingService pathFindingService;
    private final BoardSimulationHelper boardSimulationHelper;
    private final BonusCalculator bonusCalculator;


    public OffensiveMoveCalculator(BoardSimulationHelper boardSimulationHelper, BonusCalculator bonusCalculator) {
        this.pathFindingService = new PathFindingService();
        this.boardSimulationHelper = boardSimulationHelper;
        this.bonusCalculator = bonusCalculator;

    }

    /*
    public AiDecision calculate(Game game, Board board) {
        // hier kommt alles rein, was aktuell calculateOffensiveMove macht
    }*/

    // TODO: JAVADOC richtig
    /**
     * Calculates offensive move when no treasures are left (return home).
     */
    public AiDecision calculateMoveToHome(Game game, Player player, Coordinates currentPos) {
        Coordinates homePosition = player.getHomePosition();
        Board board = game.getBoard();

        int bestScore = Integer.MIN_VALUE;
        int bestPushIndex = 1;
        Direction bestPushDirection = Direction.DOWN;
        int bestRotations = 0;

        Coordinates bestPosAfterPush = currentPos;
        Coordinates bestHomeAfterPush = homePosition; // falls Home verschiebbar wäre, hier später anpassen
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
                        int dist = manhattanDistance(newPlayerPos, homePosition);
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
                        // Optional: keep deterministic order otherwise (do nothing)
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
        // If we can reach home, go as close as possible (ideally home) but avoid collisions.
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

            bestMoveTarget = findBestUnoccupiedPositionAfterPush(
                    game,
                    bestPath,
                    homePosition,
                    player.getId(),
                    bestPushIndex,
                    bestPushDirection,
                    aiPosAfterPush
            );
        } else {
            // No path: move to the best position we have after the push (could still be currentPos)
            bestMoveTarget = bestPosAfterPush;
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

                    // Wo landet das SpareTile (also das Treasure) durch diesen Push?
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
                        int dist = manhattanDistance(newPlayerPos, treasurePosAfterPush);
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

        // Move Ziel bestimmen: wenn Treasure erreichbar, direkt hin
        Coordinates moveTarget = playerPosition;
        if (bestTreasurePosAfterPush != null && bestPath != null && !bestPath.isEmpty()
                && bestPath.contains(bestTreasurePosAfterPush)) {

            if (!isPositionOccupiedAfterPush(game, bestTreasurePosAfterPush, currentPlayer.getId(),
                    bestPushIndex, bestPushDirection)) {
                moveTarget = bestTreasurePosAfterPush;
            } else {
                moveTarget = findBestUnoccupiedPositionAfterPush(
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
     * Calculates the pawn move decision for the AI player (move-only, no push).
     *
     * @param game the current state of the game
     * @return the calculated move decision for the AI player
     */
    /*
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

            // Safety: Treasure not on board (e.g. on spare tile)
            if (target == null) {
                // Then just stay or move arbitrarily safe → stay
                return new AiDecision(new AiDecision.MoveDecision(currentPos));
            }
        }

        List<Coordinates> path = pathFindingService.findPath(
                game.getBoard(),
                currentPos,
                target
        );

        // Find best unoccupied position along the path
        Coordinates moveTarget = findBestUnoccupiedPosition(
                game, path, target, currentPlayer.getId()
        );

        return new AiDecision(new AiDecision.MoveDecision(moveTarget));
    }*/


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

                // TODO: Brauch ich isReversePush wenn !board.canShift?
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

                    // Treasure-Position nach dem Push
                    Coordinates treasurePosAfterPush = boardSimulationHelper.calculatePositionAfterPush(
                            treasurePosition,
                            pushIndex,
                            pushDirection,
                            board.getRows(),
                            board.getCols()
                    );

                    // Pfad nach virtuellem Push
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

                    // =========================
                    // NEW SCORING (no evaluatePath)
                    // =========================
                    int score;
                    if (treasureReachable) {
                        // Harte Priorität: erreichbares Treasure dominiert immer.
                        // Kürzerer Pfad = höherer Score.
                        score = 1_000_000 - pathLen * 100;
                    } else {
                        // Treasure nicht erreichbar: wenigstens näher ran.
                        int dist = manhattanDistance(newPlayerPos, treasurePosAfterPush);
                        score = 10_000 - dist * 100;

                        // kleiner Bonus wenn Push die Figur bewegt
                        if (pushMovesAI) score += 50;
                    }

                    // =========================
                    // TIE-BREAKER (deterministisch)
                    // =========================
                    boolean shouldUpdate = false;

                    if (score > bestScore) {
                        shouldUpdate = true;
                    } else if (score == bestScore) {

                        // 1) reachable schlägt nicht reachable (falls Score mal gleich wird)
                        if (treasureReachable && !bestTreasureReachable) {
                            shouldUpdate = true;
                        } else if (treasureReachable == bestTreasureReachable) {

                            // 2) wenn reachable: kürzerer Pfad gewinnt
                            if (treasureReachable && pathLen < bestPathLen) {
                                shouldUpdate = true;
                            }
                            // 3) wenn nicht reachable: Push der AI bewegt bevorzugen
                            else if (!treasureReachable && pushMovesAI && !bestPushMovesAI) {
                                shouldUpdate = true;
                            }
                            // 4) deterministisch: weniger Rotation bevorzugen
                            else if (rotations < bestRotations) {
                                shouldUpdate = true;
                            }
                            // 5) deterministisch: kleinerer Index bevorzugen
                            else if (pushIndex < bestPushIndex) {
                                shouldUpdate = true;
                            }
                            // Richtung ist durch Loop-Reihenfolge ohnehin deterministisch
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

                        // Debug optional (kannst du später mit Flag kapseln)
                        System.out.println("   🎯 New best push found:");
                        System.out.println("      Push: " + pushIndex + " " + pushDirection + " (Rot " + rotations + ")");
                        System.out.println("      Score: " + score);
                        System.out.println("      Treasure reachable: " + treasureReachable);
                        System.out.println("      Path length: " + (treasureReachable ? pathLen : "n/a"));
                        System.out.println("      Treasure after push: Column " + (treasurePosAfterPush.column() + 1) +
                                ", Row " + (treasurePosAfterPush.row() + 1));
                    }
                }
            }
        }

        // Safety
        if (bestRotatedEntrances == null) {
            bestRotatedEntrances = boardSimulationHelper.calculateRotatedEntrances(
                    board.getSpareTile().getEntrances(), bestRotations
            );
        }

        // =========================
        // MOVE TARGET bestimmen (wie bei dir, nur log am Ende)
        // =========================
        // =========================
// MOVE TARGET bestimmen
// =========================
        if (bestTreasureReachable) {

            if (!isPositionOccupiedAfterPush(game, bestTreasurePosAfterPush, currentPlayer.getId(),
                    bestPushIndex, bestPushDirection)) {

                bestMoveTarget = bestTreasurePosAfterPush;

            } else {
                bestMoveTarget = findBestUnoccupiedPositionAfterPush(
                        game,
                        bestPath,
                        bestTreasurePosAfterPush,
                        currentPlayer.getId(),
                        bestPushIndex,
                        bestPushDirection,
                        bestAiPosAfterPush
                );
            }

        } else {
            System.out.println("DECISION KOMMT VON ELSE findClosestReachableToTreasureAfterVirtualPush");

            // 1) closestToTreasure genau EINMAL berechnen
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

            // 2) Default MoveTarget setzen
            if (!isPositionOccupiedAfterPush(game, closestToTreasure, currentPlayer.getId(),
                    bestPushIndex, bestPushDirection)) {

                bestMoveTarget = closestToTreasure;

            } else {
                bestMoveTarget = findBestUnoccupiedPositionAfterPush(
                        game,
                        bestPath,
                        closestToTreasure,
                        currentPlayer.getId(),
                        bestPushIndex,
                        bestPushDirection,
                        bestAiPosAfterPush
                );
            }

            // 3) Safety: wenn kein Pfad -> stay after push
            if (bestPath == null || bestPath.isEmpty()) {
                bestMoveTarget = bestAiPosAfterPush;
            }

            // 4) Bonus optional drüberlegen
            Coordinates bonusMoveTarget = bonusCalculator.chooseBonusMoveTargetAfterChosenPush(
                    game,
                    board,
                    currentPlayer,
                    bonusPositions,
                    bestPushIndex,
                    bestPushDirection,
                    bestRotatedEntrances,
                    bestAiPosAfterPush,
                    bestTreasurePosAfterPush,
                    (a, b) -> manhattanDistance(a, b),
                    new BonusCalculator.BonusHelpers() {
                        @Override
                        public boolean isPositionOccupiedAfterPush(Game game, Coordinates position, String excludePlayerId,
                                                                   int pushIndex, Direction pushDirection) {
                            return OffensiveMoveCalculator.this.isPositionOccupiedAfterPush(
                                    game, position, excludePlayerId, pushIndex, pushDirection
                            );
                        }

                        @Override
                        public Coordinates findBestUnoccupiedPositionAfterPush(Game game, List<Coordinates> path, Coordinates target,
                                                                               String currentPlayerId, int pushIndex,
                                                                               Direction pushDirection, Coordinates aiPosAfterPush) {
                            return OffensiveMoveCalculator.this.findBestUnoccupiedPositionAfterPush(
                                    game, path, target, currentPlayerId, pushIndex, pushDirection, aiPosAfterPush
                            );
                        }
                    }
            );

            if (bonusMoveTarget != null) {
                bestMoveTarget = bonusMoveTarget;
            }

            System.out.println("   🎁 Bonus check (multi): " +
                    ((bonusPositions != null) ? bonusPositions.size() : 0) +
                    " bonuses, chosen=" + (bonusMoveTarget != null));
        }



        // ✅ Final decision log jetzt korrekt (nach Bestimmung des MoveTargets)
            System.out.println("   📊 Final decision:");
            System.out.println("      Best treasure pos: Column " + (bestTreasurePosAfterPush.column() + 1) +
                    ", Row " + (bestTreasurePosAfterPush.row() + 1));
            System.out.println("      Move target: Column " + (bestMoveTarget.column() + 1) +
                    ", Row " + (bestMoveTarget.row() + 1));
            System.out.println("      Are they the same? " + bestTreasurePosAfterPush.equals(bestMoveTarget));
            System.out.println("      Best push: " + bestPushIndex + " " + bestPushDirection + " (rot " + bestRotations + ")");
            System.out.println("      Best score: " + bestScore);

            AiDecision.PushDecision pushDecision = new AiDecision.PushDecision(
                    bestPushIndex,
                    bestPushDirection,
                    bestRotations
            );

            AiDecision.MoveDecision moveDecision = new AiDecision.MoveDecision(bestMoveTarget);

            return new AiDecision(pushDecision, moveDecision);
    }





    // HELPER HIER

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
        int bestDist = manhattanDistance(from, treasure);

        for (Coordinates c : reachable) {
            int d = manhattanDistance(c, treasure);
            if (d < bestDist) {
                bestDist = d;
                best = c;
            }
        }

        return best;
    }


    // TODO: JAVADOC
    private Direction opposite(Direction d) {
        switch (d) {
            case UP: return Direction.DOWN;
            case DOWN: return Direction.UP;
            case LEFT: return Direction.RIGHT;
            case RIGHT: return Direction.LEFT;
        }
        throw new IllegalArgumentException();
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

    // TODO JAVADOC anpassen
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
            Direction pushDirection,
            Coordinates aiPosAfterPush) {

        if (path == null || path.isEmpty()) {
            return aiPosAfterPush;
        }

        // Prefer target if reachable and free
        if (path.contains(target) &&
                !isPositionOccupiedAfterPush(game, target, currentPlayerId, pushIndex, pushDirection)) {
            return target;
        }

        // Find closest free position along path (towards target)
        for (int i = path.size() - 1; i >= 0; i--) {
            Coordinates candidate = path.get(i);
            if (!isPositionOccupiedAfterPush(game, candidate, currentPlayerId, pushIndex, pushDirection)) {
                logStrategyAction("   ⚠️  Target occupied after push, moving to: Column " +
                        (candidate.column() + 1) + ", Row " + (candidate.row() + 1));
                return candidate;
            }
        }

        // All occupied → stay where push moved us
        logStrategyAction("   ⚠️  All positions on path occupied after push, staying at: Column " +
                (aiPosAfterPush.column() + 1) + ", Row " + (aiPosAfterPush.row() + 1));
        return aiPosAfterPush;
    }


    // TODO JAVADOC
    private int manhattanDistance(Coordinates a, Coordinates b) {
        return Math.abs(a.row() - b.row()) + Math.abs(a.column() - b.column());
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

    /**
     * Logs strategy actions to console for debugging.
     *
     * @param message the message to log
     */
    private void logStrategyAction(String message) {
        System.out.println(message);
    }

}

