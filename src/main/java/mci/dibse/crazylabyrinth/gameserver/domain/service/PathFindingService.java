package mci.dibse.crazylabyrinth.gameserver.domain.service;

import java.util.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Board;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;

/**
 * Domain service for pathfinding operations on the game board.
 * <p>
 * Uses the A* algorithm to determine if a valid path exists between two coordinates,
 * considering tile entrances as constraints. The Manhattan distance heuristic provides
 * efficient pathfinding on typical game board sizes.
 * </p>
 * <p>
 * This is a pure domain service with no external dependencies, instantiated directly by
 * the GameFactory to keep all game logic concerns within the domain layer.
 * </p>
 */
public class PathFindingService {

    /**
     * Internal node class for the A* pathfinding algorithm.
     * Represents a board position with associated cost values used by the algorithm.
     */
    private static class Node {
        /**
         * The board coordinates of this node.
         */
        Coordinates coordinates;

        /**
         * The actual movement cost from the start position to this node.
         */
        int gScore;

        /**
         * The estimated total cost (gScore + heuristic) from start to goal through this node.
         */
        int fScore;

        /**
         * Constructs a Node with the specified coordinates and cost values.
         * @param coordinates the board position
         * @param gScore the actual cost from start
         * @param fScore the estimated total cost
         */
        Node(Coordinates coordinates, int gScore, int fScore) {
            this.coordinates = coordinates;
            this.gScore = gScore;
            this.fScore = fScore;
        }
    }

    /**
     * Checks if a valid path exists between two board coordinates.
     * <p>
     * Returns immediately if the start and target are the same position.
     * Validates that both positions are within board bounds.
     * </p>
     * @param board the game board to search
     * @param start the starting coordinates
     * @param target the target coordinates
     * @return true if a valid path exists from start to target, false otherwise
     */
    public boolean isPathValid(Board board, Coordinates start, Coordinates target) {
        if (board == null || start == null || target == null) {
            return false;
        }
        if (start.equals(target)) {
            return true;
        }
        Tile[][] tiles = board.getTiles();
        int rows = board.getRows();
        int cols = board.getCols();
        if (isValidPosition(start, rows, cols) || isValidPosition(target, rows, cols)) {
            return false;
        }
        return aStar(tiles, start, target, rows, cols) != null;
    }

    /**
     * Finds the shortest path between two board coordinates.
     * <p>
     * Returns a list of coordinates representing the path from start to target,
     * or an empty list if no path exists. Returns a single-element list if start equals target.
     * </p>
     * @param board the game board to search
     * @param start the starting coordinates
     * @param target the target coordinates
     * @return a list of coordinates representing the path, or an empty list if no path exists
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
     * Implements the A* pathfinding algorithm for finding the shortest path on the board.
     * <p>
     * Uses Manhattan distance as the heuristic function for efficiency.
     * Considers tile entrances when determining valid moves between adjacent tiles.
     * </p>
     * @param tiles the board tiles
     * @param start the starting coordinates
     * @param target the goal coordinates
     * @param rows the number of rows on the board
     * @param cols the number of columns on the board
     * @return a list of coordinates representing the path, or null if no path exists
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
        int row = current.row();
        int column = current.column();
        Tile currentTile = tiles[row][column];
        if (currentTile == null || currentTile.getEntrances() == null) {
            return neighbors;
        }
        Set<Direction> currentEntrances = currentTile.getEntrances();
        if (currentEntrances.contains(Direction.UP) && row > 0) {
            Coordinates neighbor = new Coordinates(row - 1, column);
            Tile neighborTile = tiles[row - 1][column];
            if (neighborTile != null
                    && neighborTile.getEntrances() != null
                    && neighborTile.getEntrances().contains(Direction.DOWN)) {
                neighbors.add(neighbor);
            }
        }
        if (currentEntrances.contains(Direction.DOWN) && row < rows - 1) {
            Coordinates neighbor = new Coordinates(row + 1, column);
            Tile neighborTile = tiles[row + 1][column];
            if (neighborTile != null
                    && neighborTile.getEntrances() != null
                    && neighborTile.getEntrances().contains(Direction.UP)) {
                neighbors.add(neighbor);
            }
        }
        if (currentEntrances.contains(Direction.LEFT) && column > 0) {
            Coordinates neighbor = new Coordinates(row , column - 1);
            Tile neighborTile = tiles[row][column - 1];
            if (neighborTile != null
                    && neighborTile.getEntrances() != null
                    && neighborTile.getEntrances().contains(Direction.RIGHT)) {
                neighbors.add(neighbor);
            }
        }
        if (currentEntrances.contains(Direction.RIGHT) && column < cols - 1) {
            Coordinates neighbor = new Coordinates(row , column + 1);
            Tile neighborTile = tiles[row][column + 1];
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
        return coordinates.column() < 0
                || coordinates.column() >= cols
                || coordinates.row() < 0
                || coordinates.row() >= rows;
    }

    /**
     * Calculates the Manhattan distance between two coordinates.
     * @param a first coordinate
     * @param b second coordinate
     * @return Manhattan distance (sum of absolute differences in column and row)
     */
    private int manhattanDistance(Coordinates a, Coordinates b) {
        return Math.abs(a.column() - b.column()) + Math.abs(a.row() - b.row());
    }
}
