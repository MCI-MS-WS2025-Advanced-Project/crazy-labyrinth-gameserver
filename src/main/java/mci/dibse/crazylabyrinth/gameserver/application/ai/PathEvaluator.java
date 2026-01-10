package mci.dibse.crazylabyrinth.gameserver.application.ai;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Board;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Helper class for evaluating paths and finding optimal reachable positions.
 * Contains logic for scoring paths and finding positions closest to targets.
 */
@Component
public class PathEvaluator {

    private final PathFindingService pathFindingService;
    private final BoardSimulationHelper boardSimulationHelper;

    public PathEvaluator(BoardSimulationHelper boardSimulationHelper) {
        this.pathFindingService = new PathFindingService();
        this.boardSimulationHelper = boardSimulationHelper;
    }

    /**
     * Evaluates the quality of a path to a treasure.
     * Paths that reach the treasure get higher scores.
     * Shorter paths are preferred over longer ones.
     *
     * @param path the path to evaluate (can be null)
     * @param treasure the target treasure coordinates
     * @return score for this path (higher is better)
     */
    public int evaluatePath(List<Coordinates> path, Coordinates treasure) {
        if (path == null || path.isEmpty()) {
            return 0;
        }

        if (path.contains(treasure)) {
            return 10000 - path.size(); // Treasure reachable! Bonus - path length
        }

        return 1000 - path.size(); // Path exists but doesn't reach treasure
    }

    /**
     * Finds the reachable position that is closest to the treasure after a virtual push.
     * Uses BFS to explore reachable positions within a limited number of steps.
     *
     * @param board the game board
     * @param pushIndex the index where the push occurs
     * @param pushDirection the direction of the push
     * @param rotatedEntrances the rotated entrances of the spare tile
     * @param from the starting position (typically player position after push)
     * @param treasure the target treasure coordinates
     * @return the closest reachable coordinate to the treasure
     */
    public Coordinates findClosestReachableToTreasure(
            Board board,
            int pushIndex,
            Direction pushDirection,
            List<Direction> rotatedEntrances,
            Coordinates from,
            Coordinates treasure
    ) {
        Coordinates best = from;
        double bestDistance = boardSimulationHelper.calculateDistance(from, treasure);

        Queue<Coordinates> queue = new LinkedList<>();
        Set<Coordinates> visited = new HashSet<>();

        queue.add(from);
        visited.add(from);

        int maxSteps = 10; // Only look 10 steps ahead
        int currentStep = 0;

        while (!queue.isEmpty() && currentStep < maxSteps) {
            int levelSize = queue.size();

            for (int i = 0; i < levelSize; i++) {
                Coordinates current = queue.poll();

                // Check if this position is better
                double distance = boardSimulationHelper.calculateDistance(current, treasure);
                if (distance < bestDistance) {
                    // Validate that path exists
                    List<Coordinates> path = pathFindingService.findPathAfterVirtualPush(
                            board, pushIndex, pushDirection, rotatedEntrances, from, current
                    );

                    if (path != null && !path.isEmpty()) {
                        best = current;
                        bestDistance = distance;
                    }
                }

                // Add neighbors
                for (Direction dir : new Direction[]{Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT}) {
                    Coordinates next = boardSimulationHelper.getNeighbor(current, dir, board);
                    if (next != null && !visited.contains(next)) {
                        visited.add(next);
                        queue.add(next);
                    }
                }
            }

            currentStep++;
        }

        return best;
    }
}