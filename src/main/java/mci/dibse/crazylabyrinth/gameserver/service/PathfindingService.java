package mci.dibse.crazylabyrinth.gameserver.service;

import java.util.List;
import mci.dibse.crazylabyrinth.gameserver.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.model.GameBoard;

/**
 * Service for pathfinding on the game board using A* algorithm.
 * Considers tile entrances to determine valid moves between tiles.
 * Uses Manhattan distance heuristic for optimal performance on larger boards.
 */
public interface PathfindingService {

    /**
     * Finds if a path exists from start to target coordinates on the game board.
     * Uses A* algorithm with Manhattan distance heuristic for optimal performance.
     *
     * @param gameBoard the game board
     * @param start the starting coordinates
     * @param target the target coordinates
     * @return true if a valid path exists, false otherwise
     */
    boolean isPathValid(GameBoard gameBoard, Coordinates start, Coordinates target);

    /**
     * Finds the shortest path from start to target coordinates using A* algorithm.
     *
     * @param gameBoard the game board
     * @param start the starting coordinates
     * @param target the target coordinates
     * @return list of coordinates representing the path (including start and target),
     *         or empty list if no path exists
     */
    List<Coordinates> findPath(GameBoard gameBoard, Coordinates start, Coordinates target);
}

