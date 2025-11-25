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
 * Service for pathfinding on the game board using A* algorithm.
 * Considers tile entrances to determine valid moves between tiles.
 * Uses Manhattan distance heuristic for optimal performance on larger boards.
 */
@Service
public class PathfindingService {

    private static final Logger log = LoggerFactory.getLogger(PathfindingService.class);

    /**
     * Internal node class for A* algorithm.
     */
    private static class Node {
        Coordinates coordinates;
        int gScore; // Actual cost from start
        int fScore; // gScore + heuristic

        Node(Coordinates coordinates, int gScore, int fScore) {
            this.coordinates = coordinates;
            this.gScore = gScore;
            this.fScore = fScore;
        }
    }

    /**
     * Finds if a path exists from start to target coordinates on the game board.
     * Uses A* algorithm with Manhattan distance heuristic for optimal performance.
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

        if (start.equals(target)) {
            return true;
        }

        Tile[][] tiles = gameBoard.getTiles();
        int rows = gameBoard.getRows();
        int cols = gameBoard.getCols();

        if (isOutOfBounds(start, rows, cols) || isOutOfBounds(target, rows, cols)) {
            log.debug("Coordinates out of bounds: start={}, target={}", start, target);
            return false;
        }

        return aStar(tiles, start, target, rows, cols) != null;
    }

    /**
     * Finds the shortest path from start to target coordinates using A* algorithm.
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

        if (isOutOfBounds(start, rows, cols) || isOutOfBounds(target, rows, cols)) {
            return Collections.emptyList();
        }

        List<Coordinates> path = aStar(tiles, start, target, rows, cols);
        return path != null ? path : Collections.emptyList();
    }

    /**
     * A* algorithm implementation for pathfinding.
     * Uses Manhattan distance as the heuristic function.
     *
     * @return list of coordinates representing the path, or null if no path exists
     */
    private List<Coordinates> aStar(Tile[][] tiles, Coordinates start, Coordinates target,
            int rows, int cols) {
        // Priority queue ordered by fScore (gScore + heuristic)
        PriorityQueue<Node> openSet = new PriorityQueue<>(Comparator.comparingInt(n -> n.fScore));
        Map<Coordinates, Coordinates> cameFrom = new HashMap<>();
        Map<Coordinates, Integer> gScore = new HashMap<>();
        Set<Coordinates> closedSet = new HashSet<>();

        // Initialize starting node
        int h = getManhattanDistance(start, target);
        openSet.offer(new Node(start, 0, h));
        gScore.put(start, 0);

        while (!openSet.isEmpty()) {
            Node current = openSet.poll();
            Coordinates currentcoordinates = current.coordinates;

            // Goal reached
            if (currentcoordinates.equals(target)) {
                return reconstructPath(cameFrom, target);
            }

            // Skip if already processed
            if (closedSet.contains(currentcoordinates)) {
                continue;
            }
            closedSet.add(currentcoordinates);

            // Explore neighbors
            int currentGScore = gScore.get(currentcoordinates);
            for (Coordinates neighbor : getValidNeighbors(tiles, currentcoordinates, rows, cols)) {
                if (closedSet.contains(neighbor)) {
                    continue;
                }

                int tentativeGScore = currentGScore + 1; // Cost is 1 per move
                int neighborGScore = gScore.getOrDefault(neighbor, Integer.MAX_VALUE);

                if (tentativeGScore < neighborGScore) {
                    // This path to neighbor is better
                    cameFrom.put(neighbor, currentcoordinates);
                    gScore.put(neighbor, tentativeGScore);
                    int fScore = tentativeGScore + getManhattanDistance(neighbor, target);
                    openSet.offer(new Node(neighbor, tentativeGScore, fScore));
                }
            }
        }

        return null; // No path found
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
    private boolean isOutOfBounds(Coordinates coordinates, int rows, int cols) {
        return coordinates.getX() < 0 || coordinates.getX() >= cols || coordinates.getY() < 0
                || coordinates.getY() >= rows;
    }

    /**
     * Calculates the Manhattan distance between two coordinates.
     * This is used as the heuristic function for A* algorithm.
     * The Manhattan distance is admissible (never overestimates) and consistent,
     * ensuring A* finds the optimal path.
     *
     * @param a first coordinate
     * @param b second coordinate
     * @return Manhattan distance (sum of absolute differences in x and y)
     */
    private int getManhattanDistance(Coordinates a, Coordinates b) {
        return Math.abs(a.getX() - b.getX()) + Math.abs(a.getY() - b.getY());
    }
}

