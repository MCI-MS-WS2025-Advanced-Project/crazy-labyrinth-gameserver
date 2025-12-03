package mci.dibse.crazylabyrinth.gameserver.domain.service;

import java.util.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Board;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

/**
 * Domain service for pathfinding on the game board using the A* algorithm.
 * <p>
 * Considers tile entrances to determine valid moves between tiles.
 * Uses Manhattan distance heuristic for optimal performance on larger boards.
 * </p>
 * <p>
 * This is a pure domain service with no framework dependencies.
 * It is registered as a Spring bean in DomainServiceConfiguration.
 * </p>
 */
@Service
public class PathFindingService {

    /** Logger for debugging and error reporting. */
    private static final Logger log = LoggerFactory.getLogger(PathFindingService.class);

    /**
     * Internal node class for A* algorithm.
     * Represents a position on the board with associated cost values.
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
     * Checks if a valid path exists between start and target coordinates on the board.
     * @param board the game board
     * @param start the starting coordinates
     * @param target the target coordinates
     * @return true if a path exists, false otherwise
     */
    public boolean isPathValid(Board board, Coordinates start, Coordinates target) {
        if (board == null || start == null || target == null) {
            log.debug("Invalid input: board, start, or target is null");
            return false;
        }
        if (start.equals(target)) {
            return true;
        }
        Tile[][] tiles = board.getTiles();
        int rows = board.getRows();
        int cols = board.getCols();
        if (isValidPosition(start, rows, cols) || isValidPosition(target, rows, cols)) {
            log.debug("Coordinates out of bounds: start={}, target={}", start, target);
            return false;
        }
        return aStar(tiles, start, target, rows, cols) != null;
    }

    /**
     * Finds a path between start and target coordinates on the board using A* algorithm.
     * @param board the game board
     * @param start the starting coordinates
     * @param target the target coordinates
     * @return list of coordinates representing the path, or empty list if no path exists
     */
    public List<Coordinates> findPath(Board board, Coordinates start, Coordinates target) {
        if (board == null || start == null || target == null) {
            return Collections.emptyList();
        }
        if (start.equals(target)) {
            return Collections.singletonList(start);
        }
        Tile[][] tiles = board.getTiles();
        int rows = board.getRows();
        int cols = board.getCols();
        if (isValidPosition(start, rows, cols) || isValidPosition(target, rows, cols)) {
            return Collections.emptyList();
        }
        List<Coordinates> path = aStar(tiles, start, target, rows, cols);
        return path != null ? path : Collections.emptyList();
    }

    /**
     * A* algorithm implementation for pathfinding.
     * Uses Manhattan distance as the heuristic function.
     * @param tiles the board tiles
     * @param start the starting coordinates
     * @param target the target coordinates
     * @param rows number of rows in the board
     * @param cols number of columns in the board
     * @return list of coordinates representing the path, or null if no path exists
     */
    private List<Coordinates> aStar(
            Tile[][] tiles, Coordinates start, Coordinates target, int rows, int cols) {
        PriorityQueue<Node> openSet = new PriorityQueue<>(Comparator.comparingInt(n -> n.fScore));
        Map<Coordinates, Coordinates> cameFrom = new HashMap<>();
        Map<Coordinates, Integer> gScore = new HashMap<>();
        Set<Coordinates> closedSet = new HashSet<>();
        int h = manhattanDistance(start, target);
        openSet.offer(new Node(start, 0, h));
        gScore.put(start, 0);
        while (!openSet.isEmpty()) {
            Node current = openSet.poll();
            Coordinates currentcoordinates = current.coordinates;
            if (currentcoordinates.equals(target)) {
                return reconstructPath(cameFrom, target);
            }
            if (closedSet.contains(currentcoordinates)) {
                continue;
            }
            closedSet.add(currentcoordinates);
            int currentGScore = gScore.get(currentcoordinates);
            for (Coordinates neighbor : getValidNeighbors(tiles, currentcoordinates, rows, cols)) {
                if (closedSet.contains(neighbor)) {
                    continue;
                }
                int tentativeGScore = currentGScore + 1;
                int neighborGScore = gScore.getOrDefault(neighbor, Integer.MAX_VALUE);
                if (tentativeGScore < neighborGScore) {
                    cameFrom.put(neighbor, currentcoordinates);
                    gScore.put(neighbor, tentativeGScore);
                    int fScore = tentativeGScore + manhattanDistance(neighbor, target);
                    openSet.offer(new Node(neighbor, tentativeGScore, fScore));
                }
            }
        }
        return null;
    }

    /**
     * Reconstructs the path from the cameFrom map.
     * @param cameFrom map of coordinates and their predecessors
     * @param target the target coordinates
     * @return list of coordinates representing the path
     */
    private List<Coordinates> reconstructPath(
            Map<Coordinates, Coordinates> cameFrom, Coordinates target) {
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
     * @param tiles the board tiles
     * @param current the current coordinates
     * @param rows number of rows in the board
     * @param cols number of columns in the board
     * @return list of valid neighboring coordinates
     */
    private List<Coordinates> getValidNeighbors(
            Tile[][] tiles, Coordinates current, int rows, int cols) {
        List<Coordinates> neighbors = new ArrayList<>();
        int x = current.x();
        int y = current.y();
        Tile currentTile = tiles[y][x];
        if (currentTile == null || currentTile.getEntrances() == null) {
            return neighbors;
        }
        Set<Direction> currentEntrances = currentTile.getEntrances();
        if (currentEntrances.contains(Direction.UP) && y > 0) {
            Coordinates neighbor = new Coordinates(x, y - 1);
            Tile neighborTile = tiles[y - 1][x];
            if (neighborTile != null
                    && neighborTile.getEntrances() != null
                    && neighborTile.getEntrances().contains(Direction.DOWN)) {
                neighbors.add(neighbor);
            }
        }
        if (currentEntrances.contains(Direction.DOWN) && y < rows - 1) {
            Coordinates neighbor = new Coordinates(x, y + 1);
            Tile neighborTile = tiles[y + 1][x];
            if (neighborTile != null
                    && neighborTile.getEntrances() != null
                    && neighborTile.getEntrances().contains(Direction.UP)) {
                neighbors.add(neighbor);
            }
        }
        if (currentEntrances.contains(Direction.LEFT) && x > 0) {
            Coordinates neighbor = new Coordinates(x - 1, y);
            Tile neighborTile = tiles[y][x - 1];
            if (neighborTile != null
                    && neighborTile.getEntrances() != null
                    && neighborTile.getEntrances().contains(Direction.RIGHT)) {
                neighbors.add(neighbor);
            }
        }
        if (currentEntrances.contains(Direction.RIGHT) && x < cols - 1) {
            Coordinates neighbor = new Coordinates(x + 1, y);
            Tile neighborTile = tiles[y][x + 1];
            if (neighborTile != null
                    && neighborTile.getEntrances() != null
                    && neighborTile.getEntrances().contains(Direction.LEFT)) {
                neighbors.add(neighbor);
            }
        }
        return neighbors;
    }

    /**
     * Checks if coordinates are within board bounds.
     * @param coordinates the coordinates to check
     * @param rows number of rows in the board
     * @param cols number of columns in the board
     * @return true if out of bounds, false otherwise
     */
    private boolean isValidPosition(Coordinates coordinates, int rows, int cols) {
        return coordinates.x() < 0
                || coordinates.x() >= cols
                || coordinates.y() < 0
                || coordinates.y() >= rows;
    }

    /**
     * Calculates the Manhattan distance between two coordinates.
     * @param a first coordinate
     * @param b second coordinate
     * @return Manhattan distance (sum of absolute differences in x and y)
     */
    private int manhattanDistance(Coordinates a, Coordinates b) {
        return Math.abs(a.x() - b.x()) + Math.abs(a.y() - b.y());
    }
}
