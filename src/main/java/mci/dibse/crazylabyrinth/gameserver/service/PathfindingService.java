package mci.dibse.crazylabyrinth.gameserver.service;

import java.util.*;
import mci.dibse.crazylabyrinth.gameserver.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.model.GameBoard;
import mci.dibse.crazylabyrinth.gameserver.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.model.enums.Direction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Service for pathfinding on the game board using BFS algorithm.
 * Considers tile entrances to determine valid moves between tiles.
 */
@Service
public class PathfindingService {

    private static final Logger log = LoggerFactory.getLogger(PathfindingService.class);

    /**
     * Finds if a path exists from start to target coordinates on the game board.
     * Uses BFS (Breadth-First Search) algorithm for optimal shortest path finding.
     *
     * @param gameBoard the game board
     * @param start the starting coordinates
     * @param target the target coordinates
     * @return true if a valid path exists, false otherwise
     */
    public boolean isPathValid(GameBoard gameBoard, Coordinates start, Coordinates target) {
        if (gameBoard == null || start == null || target == null) {
            log.debug("Invalid input: gameBoard, start, or target is null");
            return false;
        }

        // If start and target are the same, no movement needed
        if (start.equals(target)) {
            return true;
        }

        Tile[][] tiles = gameBoard.getTiles();
        int rows = gameBoard.getRows();
        int cols = gameBoard.getCols();

        // Validate coordinates are within bounds
        if (!isInBounds(start, rows, cols) || !isInBounds(target, rows, cols)) {
            log.debug("Coordinates out of bounds: start={}, target={}", start, target);
            return false;
        }

        return bfs(tiles, start, target, rows, cols);
    }

    /**
     * Finds the shortest path from start to target coordinates.
     *
     * @param gameBoard the game board
     * @param start the starting coordinates
     * @param target the target coordinates
     * @return list of coordinates representing the path (including start and target),
     *         or empty list if no path exists
     */
    public List<Coordinates> findPath(GameBoard gameBoard, Coordinates start, Coordinates target) {
        if (gameBoard == null || start == null || target == null) {
            return Collections.emptyList();
        }

        if (start.equals(target)) {
            return Collections.singletonList(start);
        }

        Tile[][] tiles = gameBoard.getTiles();
        int rows = gameBoard.getRows();
        int cols = gameBoard.getCols();

        if (!isInBounds(start, rows, cols) || !isInBounds(target, rows, cols)) {
            return Collections.emptyList();
        }

        return bfsWithPath(tiles, start, target, rows, cols);
    }

    /**
     * BFS algorithm to check if a path exists.
     */
    private boolean bfs(Tile[][] tiles, Coordinates start, Coordinates target, int rows, int cols) {
        Queue<Coordinates> queue = new LinkedList<>();
        Set<Coordinates> visited = new HashSet<>();

        queue.offer(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            Coordinates current = queue.poll();

            if (current.equals(target)) {
                return true;
            }

            // Explore all valid neighbors
            for (Coordinates neighbor : getValidNeighbors(tiles, current, rows, cols)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.offer(neighbor);
                }
            }
        }

        return false;
    }

    /**
     * BFS algorithm that returns the actual path.
     */
    private List<Coordinates> bfsWithPath(Tile[][] tiles, Coordinates start, Coordinates target,
            int rows, int cols) {
        Queue<Coordinates> queue = new LinkedList<>();
        Map<Coordinates, Coordinates> cameFrom = new HashMap<>();
        Set<Coordinates> visited = new HashSet<>();

        queue.offer(start);
        visited.add(start);
        cameFrom.put(start, null);

        while (!queue.isEmpty()) {
            Coordinates current = queue.poll();

            if (current.equals(target)) {
                return reconstructPath(cameFrom, target);
            }

            for (Coordinates neighbor : getValidNeighbors(tiles, current, rows, cols)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    cameFrom.put(neighbor, current);
                    queue.offer(neighbor);
                }
            }
        }

        return Collections.emptyList();
    }

    /**
     * Reconstructs the path from the cameFrom map.
     */
    private List<Coordinates> reconstructPath(Map<Coordinates, Coordinates> cameFrom,
            Coordinates target) {
        List<Coordinates> path = new ArrayList<>();
        Coordinates current = target;

        while (current != null) {
            path.add(current);
            current = cameFrom.get(current);
        }

        Collections.reverse(path);
        return path;
    }

    /**
     * Gets all valid neighboring coordinates that can be reached from the current position.
     * Considers tile entrances to determine if movement is possible.
     */
    private List<Coordinates> getValidNeighbors(Tile[][] tiles, Coordinates current, int rows,
            int cols) {
        List<Coordinates> neighbors = new ArrayList<>();
        int x = current.getX();
        int y = current.getY();

        Tile currentTile = tiles[y][x];
        if (currentTile == null || currentTile.getEntrances() == null) {
            return neighbors;
        }

        List<Direction> currentEntrances = currentTile.getEntrances();

        // Check each direction
        if (currentEntrances.contains(Direction.UP) && y > 0) {
            Coordinates neighbor = new Coordinates(x, y - 1);
            Tile neighborTile = tiles[y - 1][x];
            if (neighborTile != null && neighborTile.getEntrances() != null
                    && neighborTile.getEntrances().contains(Direction.DOWN)) {
                neighbors.add(neighbor);
            }
        }

        if (currentEntrances.contains(Direction.DOWN) && y < rows - 1) {
            Coordinates neighbor = new Coordinates(x, y + 1);
            Tile neighborTile = tiles[y + 1][x];
            if (neighborTile != null && neighborTile.getEntrances() != null
                    && neighborTile.getEntrances().contains(Direction.UP)) {
                neighbors.add(neighbor);
            }
        }

        if (currentEntrances.contains(Direction.LEFT) && x > 0) {
            Coordinates neighbor = new Coordinates(x - 1, y);
            Tile neighborTile = tiles[y][x - 1];
            if (neighborTile != null && neighborTile.getEntrances() != null
                    && neighborTile.getEntrances().contains(Direction.RIGHT)) {
                neighbors.add(neighbor);
            }
        }

        if (currentEntrances.contains(Direction.RIGHT) && x < cols - 1) {
            Coordinates neighbor = new Coordinates(x + 1, y);
            Tile neighborTile = tiles[y][x + 1];
            if (neighborTile != null && neighborTile.getEntrances() != null
                    && neighborTile.getEntrances().contains(Direction.LEFT)) {
                neighbors.add(neighbor);
            }
        }

        return neighbors;
    }

    /**
     * Checks if coordinates are within board bounds.
     */
    private boolean isInBounds(Coordinates coords, int rows, int cols) {
        return coords.getX() >= 0 && coords.getX() < cols && coords.getY() >= 0
                && coords.getY() < rows;
    }

    /**
     * Calculates the Manhattan distance between two coordinates.
     * Useful for heuristic purposes or distance calculations.
     *
     * @param a first coordinate
     * @param b second coordinate
     * @return Manhattan distance
     */
    public int getManhattanDistance(Coordinates a, Coordinates b) {
        return Math.abs(a.getX() - b.getX()) + Math.abs(a.getY() - b.getY());
    }
}

