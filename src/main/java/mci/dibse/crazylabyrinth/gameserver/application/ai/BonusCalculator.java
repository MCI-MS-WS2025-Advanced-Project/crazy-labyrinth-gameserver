package mci.dibse.crazylabyrinth.gameserver.application.ai;

import mci.dibse.crazylabyrinth.gameserver.domain.model.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Application-level helper for selecting an opportunistic bonus pickup target.
 * <p>
 * This calculator is evaluated <em>after</em> a push decision has already been made (typically for the
 * treasure-oriented turn). It therefore does not search alternative pushes; instead, it reuses the
 * already chosen virtual-push inputs and checks whether a reachable bonus lies "on the way" without
 * significantly harming progress towards the primary goal.
 * </p>
 *
 * <p>
 * The method is deterministic given the provided inputs and performs no state changes. It relies on
 * virtual-push pathfinding and simple heuristics (path length, occupancy penalty, proximity to goal).
 * </p>
 */
@Component
public class BonusCalculator {

    private final BoardSimulationHelper boardSimulationHelper;
    private final PathFindingService pathFindingService;
    private final MoveTargetHelper moveTargetHelper;

    /**
     * Creates a {@code BonusCalculator} with required helper components.
     *
     * @param boardSimulationHelper helper for board-related calculations (e.g., Manhattan distance, coordinate shifts)
     * @param moveTargetHelper helper for occupancy checks and selecting alternative unoccupied targets
     */
    public BonusCalculator(BoardSimulationHelper boardSimulationHelper, MoveTargetHelper moveTargetHelper) {
        this.boardSimulationHelper = boardSimulationHelper;
        this.moveTargetHelper = moveTargetHelper;
        this.pathFindingService = new PathFindingService();
    }

    /**
     * Selects a bonus move target using an already chosen push configuration.
     * <p>
     * The method evaluates all provided bonus positions by mapping them through the already selected push
     * (virtual coordinate shift) and checking reachability via virtual-push pathfinding. A bonus is only
     * considered if it is reachable and does not meaningfully detour from the primary goal (heuristic:
     * distance-from-bonus to goal compared to the direct distance).
     * </p>
     *
     * <p>
     * Among feasible bonus candidates, the method prefers shorter paths to the bonus and penalizes targets
     * that would be occupied by another player after the push. If the best target is occupied, an alternative
     * unoccupied position along the computed path is selected.
     * </p>
     *
     * @param game the current game state (used for occupancy evaluation)
     * @param board the current board state (base for virtual-push pathfinding)
     * @param currentPlayer the AI player for whom the decision is made
     * @param bonusPositions list of current bonus tile positions (pre-push coordinates)
     * @param bestPushIndex the already chosen push index
     * @param bestPushDirection the already chosen push direction
     * @param bestRotatedEntrances the spare-tile entrances after rotation for the chosen push
     * @param bestAiPosAfterPush the AI position after applying the chosen push
     * @param bestGoalPosAfterPush the primary goal position after applying the chosen push
     * @return the chosen bonus move target (post-push coordinates), or {@code null} if no suitable bonus target exists
     */
    public Coordinates chooseBonusMoveTargetAfterChosenPush(
            Game game,
            Board board,
            Player currentPlayer,
            List<Coordinates> bonusPositions,
            int bestPushIndex,
            Direction bestPushDirection,
            List<Direction> bestRotatedEntrances,
            Coordinates bestAiPosAfterPush,
            Coordinates bestGoalPosAfterPush
    ) {
        if (bonusPositions == null || bonusPositions.isEmpty()) return null;
        if (bestRotatedEntrances == null) return null;
        if (bestAiPosAfterPush == null || bestGoalPosAfterPush == null) return null;

        Coordinates bonusMoveTarget = null;
        int bestBonusScore = Integer.MIN_VALUE;

        int distNow = boardSimulationHelper.manhattanDistance(bestAiPosAfterPush, bestGoalPosAfterPush);

        for (Coordinates bonusPos : bonusPositions) {
            if (bonusPos == null) continue;

            Coordinates bonusPosAfterPush = boardSimulationHelper.calculatePositionAfterPush(
                    bonusPos,
                    bestPushIndex,
                    bestPushDirection,
                    board.getRows(),
                    board.getCols()
            );

            List<Coordinates> pathToBonus = pathFindingService.findPathAfterVirtualPush(
                    board,
                    bestPushIndex,
                    bestPushDirection,
                    bestRotatedEntrances,
                    bestAiPosAfterPush,
                    bonusPosAfterPush
            );

            boolean bonusReachable = pathToBonus != null && !pathToBonus.isEmpty()
                    && pathToBonus.contains(bonusPosAfterPush);

            if (!bonusReachable) continue;

            int distFromBonus = boardSimulationHelper.manhattanDistance(bonusPosAfterPush, bestGoalPosAfterPush);
            boolean bonusOnWay = distFromBonus <= distNow + 1;
            if (!bonusOnWay) continue;

            int pathLen = pathToBonus.size() - 1;
            int score = 100_000 - pathLen * 100;

            boolean occupied = moveTargetHelper.isPositionOccupiedAfterPush(
                    game, bonusPosAfterPush, currentPlayer.getId(), bestPushIndex, bestPushDirection
            );
            if (occupied) score -= 500;

            if (score > bestBonusScore) {
                bonusMoveTarget = !occupied
                        ? bonusPosAfterPush
                        : moveTargetHelper.findBestUnoccupiedPositionAfterPush(
                        game, pathToBonus, bonusPosAfterPush, currentPlayer.getId(),
                        bestPushIndex, bestPushDirection, bestAiPosAfterPush
                );
                bestBonusScore = score;
            }
        }

        return bonusMoveTarget;
    }

    /**
     * Selects a reachable bonus target without performing any tile push.
     * <p>
     * The method evaluates all provided bonus positions and chooses a bonus only if it is reachable
     * from the current player position and does not create a meaningful detour relative to the primary goal.
     * The detour check is based on Manhattan distance: a bonus is considered "on the way" if the distance
     * from the bonus to the goal is at most {@code dist(player, goal) + 1}.
     * </p>
     *
     * <p>
     * Candidates are scored primarily by shortest path length to the bonus. Occupied bonus tiles are penalized.
     * If the best-scoring bonus tile is occupied, the method selects the closest unoccupied alternative position
     * along the computed path; if none exists, it falls back to {@code playerPos}.
     * </p>
     *
     * @param game the current game state (used for occupancy checks)
     * @param board the current board state used for pathfinding
     * @param currentPlayer the player for whom the move target is chosen
     * @param bonusPositions list of bonus tile positions to consider
     * @param playerPos the current player position
     * @param goalPos the primary goal position (treasure or home) used for the detour heuristic
     * @return the chosen bonus move target, or {@code null} if no suitable bonus can be taken
     */
    public Coordinates chooseBonusMoveTargetWithoutPush(
            Game game,
            Board board,
            Player currentPlayer,
            List<Coordinates> bonusPositions,
            Coordinates playerPos,
            Coordinates goalPos
    ) {
        if (bonusPositions == null || bonusPositions.isEmpty()) return null;
        if (playerPos == null || goalPos == null) return null;

        Coordinates bestBonusTarget = null;
        int bestBonusScore = Integer.MIN_VALUE;

        int distNow = boardSimulationHelper.manhattanDistance(playerPos, goalPos);

        for (Coordinates bonusPos : bonusPositions) {
            if (bonusPos == null) continue;

            List<Coordinates> pathToBonus = pathFindingService.findPath(board, playerPos, bonusPos);
            boolean bonusReachable = pathToBonus != null && !pathToBonus.isEmpty() && pathToBonus.contains(bonusPos);
            if (!bonusReachable) continue;

            int distFromBonus = boardSimulationHelper.manhattanDistance(bonusPos, goalPos);
            boolean bonusOnWay = distFromBonus <= distNow + 1;
            if (!bonusOnWay) continue;

            int pathLen = pathToBonus.size() - 1;
            int score = 100_000 - pathLen * 100;

            boolean occupied = moveTargetHelper.isPositionOccupied(game, bonusPos, currentPlayer.getId());
            if (occupied) score -= 500;

            if (score > bestBonusScore) {
                bestBonusScore = score;

                if (!occupied) {
                    bestBonusTarget = bonusPos;
                } else {
                    bestBonusTarget = findBestUnoccupiedOnPath(game, pathToBonus, currentPlayer.getId(), playerPos);
                }
            }
        }

        return bestBonusTarget;
    }

    /**
     * Returns the best unoccupied coordinate along a given path.
     * <p>
     * The path is scanned backwards (from the end towards the start) to find the farthest reachable
     * position that is not occupied by another player. This is used as a fallback when the intended
     * target tile is occupied.
     * </p>
     *
     * @param game the current game state (used for occupancy checks)
     * @param path the path to scan for a free position
     * @param myPlayerId the id of the current player (excluded from the occupancy check)
     * @param fallback coordinate to return if no unoccupied position exists (or path is empty)
     * @return the farthest unoccupied coordinate on the path, or {@code fallback} if none is found
     */
    private Coordinates findBestUnoccupiedOnPath(Game game, List<Coordinates> path, String myPlayerId, Coordinates fallback) {
        if (path == null || path.isEmpty()) return fallback;
        for (int i = path.size() - 1; i >= 0; i--) {
            Coordinates c = path.get(i);
            if (c == null) continue;
            if (!moveTargetHelper.isPositionOccupied(game, c, myPlayerId)) {
                return c;
            }
        }
        return fallback;
    }


}
