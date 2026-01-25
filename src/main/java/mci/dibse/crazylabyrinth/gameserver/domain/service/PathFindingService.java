package mci.dibse.crazylabyrinth.gameserver.domain.service;

import java.util.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Board;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;

// TODO: JAVA DOC überarbeiten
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
        int column = current.column();
        int row = current.row();
        Tile currentTile = tiles[row][column];
        if (currentTile == null || currentTile.getEntrances() == null) {
            return neighbors;
        }
        Set<Direction> currentEntrances = currentTile.getEntrances();
        if (currentEntrances.contains(Direction.UP) && row > 0) {
            Coordinates neighbor = new Coordinates(row-1, column);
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
            Coordinates neighbor = new Coordinates(row, column - 1);
            Tile neighborTile = tiles[row][column - 1];
            if (neighborTile != null
                    && neighborTile.getEntrances() != null
                    && neighborTile.getEntrances().contains(Direction.RIGHT)) {
                neighbors.add(neighbor);
            }
        }
        if (currentEntrances.contains(Direction.RIGHT) && column < cols - 1) {
            Coordinates neighbor = new Coordinates(row, column + 1);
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
     * @return Manhattan distance (sum of absolute differences in x and y)
     */
    private int manhattanDistance(Coordinates a, Coordinates b) {
        return Math.abs(a.column() - b.column()) + Math.abs(a.row() - b.row());
    }


    /**
     * Finds a path on the board after applying a <em>virtual</em> push, using a fully constructed virtual spare tile.
     * <p>
     * This method does not modify the actual {@link Board}. Instead, it performs A* pathfinding while resolving
     * tiles through a virtual board view in which the given {@code virtualSpareTile} is inserted according to
     * {@code pushIndex}/{@code pushDirection}.
     * </p>
     *
     * <p>
     * Returns an empty list if any required input is {@code null}. If {@code start.equals(target)}, the returned list
     * contains exactly the start coordinate.
     * </p>
     *
     * @param board the original board state (not modified)
     * @param pushIndex the push index (row for LEFT/RIGHT, column for UP/DOWN)
     * @param pushDirection the push direction
     * @param virtualSpareTile the spare tile instance to insert into the virtual board state
     * @param start start coordinate (precomputed for the post-push state)
     * @param target target coordinate (precomputed for the post-push state)
     * @return a path from {@code start} to {@code target} in the virtual post-push state, or an empty list if none exists
     */
    public List<Coordinates> findPathAfterVirtualPushWithTile(
            Board board,
            int pushIndex,
            Direction pushDirection,
            Tile virtualSpareTile,
            Coordinates start,
            Coordinates target
    ) {
        if (board == null || start == null || target == null) {
            return Collections.emptyList();
        }
        if (start.equals(target)) {
            return Collections.singletonList(start);
        }

        return aStarVirtual(board, pushIndex, pushDirection, virtualSpareTile, start, target);
    }


    /**
     * Finds a path on the board after applying a <em>virtual</em> push, constructing the virtual spare tile from entrances.
     * <p>
     * This method builds a virtual spare tile based on the current board's spare tile (shape/treasure/bonus) and the given
     * {@code spareTileEntrances}, and then performs A* pathfinding on the virtual post-push board state.
     * The actual {@link Board} instance is not modified.
     * </p>
     *
     * <p>
     * Returns an empty list if any required input is {@code null}. If {@code start.equals(target)}, the returned list
     * contains exactly the start coordinate.
     * </p>
     *
     * @param board the original board state (not modified)
     * @param pushIndex the push index (row for LEFT/RIGHT, column for UP/DOWN)
     * @param pushDirection the push direction
     * @param spareTileEntrances entrances to use for the virtual spare tile (after rotation)
     * @param start start coordinate (precomputed for the post-push state)
     * @param target target coordinate (precomputed for the post-push state)
     * @return a path from {@code start} to {@code target} in the virtual post-push state, or an empty list if none exists
     */
    public List<Coordinates> findPathAfterVirtualPush(
            Board board,
            int pushIndex,
            Direction pushDirection,
            List<Direction> spareTileEntrances,
            Coordinates start,
            Coordinates target
    ) {
        if (board == null || start == null || target == null) {
            return Collections.emptyList();
        }
        if (start.equals(target)) {
            return Collections.singletonList(start);
        }

        // create virtual Tile
        Tile virtualSpareTile = new Tile(
                board.getSpareTile().getShape(),
                spareTileEntrances,
                board.getSpareTile().getTreasure(),
                board.getSpareTile().getBonus(),
                false
        );

        return aStarVirtual(board, pushIndex, pushDirection, virtualSpareTile, start, target);
    }


    /**
     * Performs A* search on a virtual board state produced by inserting {@code rotatedSpareTile} via a virtual push.
     * <p>
     * Neighbor generation is based on tile entrances in the virtual state and requires reciprocal entrances
     * between adjacent tiles (e.g., UP requires neighbor to have DOWN).
     * </p>
     *
     * @param board the original board state (not modified)
     * @param pushIndex the push index for the virtual push
     * @param pushDirection the push direction for the virtual push
     * @param rotatedSpareTile the spare tile to insert into the virtual state (already rotated)
     * @param start starting coordinate in the virtual state
     * @param target target coordinate in the virtual state
     * @return path from {@code start} to {@code target}, or an empty list if no path exists
     */
    private List<Coordinates> aStarVirtual(
            Board board,
            int pushIndex,
            Direction pushDirection,
            Tile rotatedSpareTile,
            Coordinates start,
            Coordinates target
    ) {
        int rows = board.getRows();
        int cols = board.getCols();

        PriorityQueue<Node> openSet = new PriorityQueue<>(Comparator.comparingInt(n -> n.fScore));
        Map<Coordinates, Coordinates> cameFrom = new HashMap<>();
        Map<Coordinates, Integer> gScore = new HashMap<>();
        Set<Coordinates> closedSet = new HashSet<>();

        int h = manhattanDistance(start, target);
        openSet.offer(new Node(start, 0, h));
        gScore.put(start, 0);

        while (!openSet.isEmpty()) {
            Node current = openSet.poll();
            Coordinates currentCoords = current.coordinates;

            if (currentCoords.equals(target)) {
                return reconstructPath(cameFrom, target);
            }

            if (closedSet.contains(currentCoords)) {
                continue;
            }
            closedSet.add(currentCoords);

            int currentGScore = gScore.get(currentCoords);

            for (Coordinates neighbor : getValidNeighborsVirtual(
                    board, pushIndex, pushDirection, rotatedSpareTile, currentCoords, rows, cols)) {

                if (closedSet.contains(neighbor)) {
                    continue;
                }

                int tentativeGScore = currentGScore + 1;
                int neighborGScore = gScore.getOrDefault(neighbor, Integer.MAX_VALUE);

                if (tentativeGScore < neighborGScore) {
                    cameFrom.put(neighbor, currentCoords);
                    gScore.put(neighbor, tentativeGScore);
                    int fScore = tentativeGScore + manhattanDistance(neighbor, target);
                    openSet.offer(new Node(neighbor, tentativeGScore, fScore));
                }
            }
        }

        return Collections.emptyList();
    }


    /**
     * Computes all valid neighbor coordinates from {@code current} in the virtual post-push board state.
     * <p>
     * A neighbor is considered reachable if:
     * <ul>
     *   <li>the current tile has an entrance towards the neighbor direction, and</li>
     *   <li>the neighbor tile has the reciprocal entrance back to the current tile.</li>
     * </ul>
     * Tile lookup is performed via {@link #getVirtualTileAt(Board, int, Direction, Tile, int, int)}.
     * </p>
     *
     * @param board the original board state (not modified)
     * @param pushIndex the virtual push index
     * @param pushDirection the virtual push direction
     * @param rotatedSpareTile the spare tile inserted into the virtual state (already rotated)
     * @param current current coordinate
     * @param rows board row count
     * @param cols board column count
     * @return list of reachable neighbor coordinates (may be empty)
     */
    private List<Coordinates> getValidNeighborsVirtual(
            Board board,
            int pushIndex,
            Direction pushDirection,
            Tile rotatedSpareTile,
            Coordinates current,
            int rows,
            int cols
    ) {
        List<Coordinates> neighbors = new ArrayList<>();
        int column = current.column();
        int row = current.row();

        Tile currentTile = getVirtualTileAt(board, pushIndex, pushDirection, rotatedSpareTile, row, column);

        if (currentTile == null || currentTile.getEntrances() == null) {
            return neighbors;
        }

        Set<Direction> currentEntrances = currentTile.getEntrances();

        if (currentEntrances.contains(Direction.UP) && row > 0) {
            Coordinates neighbor = new Coordinates(row - 1, column);
            Tile neighborTile = getVirtualTileAt(board, pushIndex, pushDirection, rotatedSpareTile, row - 1, column);
            if (neighborTile != null && neighborTile.getEntrances() != null
                    && neighborTile.getEntrances().contains(Direction.DOWN)) {
                neighbors.add(neighbor);
            }
        }

        if (currentEntrances.contains(Direction.DOWN) && row < rows - 1) {
            Coordinates neighbor = new Coordinates(row + 1, column);
            Tile neighborTile = getVirtualTileAt(board, pushIndex, pushDirection, rotatedSpareTile, row + 1, column);
            if (neighborTile != null && neighborTile.getEntrances() != null
                    && neighborTile.getEntrances().contains(Direction.UP)) {
                neighbors.add(neighbor);
            }
        }

        if (currentEntrances.contains(Direction.LEFT) && column > 0) {
            Coordinates neighbor = new Coordinates(row, column - 1);
            Tile neighborTile = getVirtualTileAt(board, pushIndex, pushDirection, rotatedSpareTile, row, column - 1);
            if (neighborTile != null && neighborTile.getEntrances() != null
                    && neighborTile.getEntrances().contains(Direction.RIGHT)) {
                neighbors.add(neighbor);
            }
        }

        if (currentEntrances.contains(Direction.RIGHT) && column < cols - 1) {
            Coordinates neighbor = new Coordinates(row, column + 1);
            Tile neighborTile = getVirtualTileAt(board, pushIndex, pushDirection, rotatedSpareTile, row, column + 1);
            if (neighborTile != null && neighborTile.getEntrances() != null
                    && neighborTile.getEntrances().contains(Direction.LEFT)) {
                neighbors.add(neighbor);
            }
        }

        return neighbors;
    }


    /**
     * Returns the tile at the given {@code (row, column)} as it would appear after a virtual push.
     * <p>
     * For coordinates on the affected row/column, the method maps the requested position to the corresponding
     * source position in the original board (or the insertion point, which returns {@code rotatedSpareTile}).
     * For all other positions, it returns the original board tile at the same coordinate.
     * </p>
     *
     * @param board the original board state
     * @param pushIndex the virtual push index
     * @param pushDirection the virtual push direction
     * @param rotatedSpareTile the spare tile inserted into the virtual state (already rotated)
     * @param row requested row
     * @param column requested column
     * @return the tile at {@code (row, column)} in the virtual post-push state
     */
    private Tile getVirtualTileAt(
            Board board,
            int pushIndex,
            Direction pushDirection,
            Tile rotatedSpareTile,
            int row,
            int column
    ) {
        int rows = board.getRows();
        int cols = board.getCols();

        switch (pushDirection) {
            case RIGHT:
                if (row == pushIndex) {
                    if (column == 0) return rotatedSpareTile;
                    return board.getTileAt(new Coordinates(row, column - 1));
                }
                break;
            case LEFT:
                if (row == pushIndex) {
                    if (column == cols - 1) return rotatedSpareTile;
                    return board.getTileAt(new Coordinates(row, column + 1));
                }
                break;
            case DOWN:
                if (column == pushIndex) {
                    if (row == 0) return rotatedSpareTile;
                    return board.getTileAt(new Coordinates(row - 1, column));
                }
                break;
            case UP:
                if (column == pushIndex) {
                    if (row == rows - 1) return rotatedSpareTile;
                    return board.getTileAt(new Coordinates(row + 1, column));
                }
                break;
        }

        return board.getTileAt(new Coordinates(row, column));
    }


    /**
     * Finds a path after two consecutive <em>virtual</em> pushes.
     * <p>
     * This method simulates the effect of:
     * <ol>
     *   <li>first push (including rotations applied to the current spare tile)</li>
     *   <li>the resulting new spare tile (the tile pushed out by push #1)</li>
     *   <li>second push (including rotations applied to the new spare tile)</li>
     * </ol>
     * and then performs A* pathfinding on the resulting virtual board state.
     * </p>
     *
     * <p>
     * The original {@link Board} is not modified. Returns an empty list on invalid input, and returns a
     * single-element list if {@code start.equals(target)}.
     * </p>
     *
     * @param board the original board state (not modified)
     * @param push1Index first push index
     * @param push1Direction first push direction
     * @param push1Rotations number of clockwise 90° rotations for the spare tile of push #1 (0..3)
     * @param push2Index second push index
     * @param push2Direction second push direction
     * @param push2Rotations number of clockwise 90° rotations for the spare tile of push #2 (0..3)
     * @param start starting coordinate in the virtual state <em>after both pushes</em>
     * @param target target coordinate in the virtual state <em>after both pushes</em>
     * @return a path from {@code start} to {@code target} after both pushes, or an empty list if no path exists
     */
    public List<Coordinates> findPathAfterTwoPushes(
            Board board,
            int push1Index,
            Direction push1Direction,
            int push1Rotations,
            int push2Index,
            Direction push2Direction,
            int push2Rotations,
            Coordinates start,
            Coordinates target) {


        if (board == null || start == null || target == null) {

            return Collections.emptyList();
        }
        if (start.equals(target)) {

            return Collections.singletonList(start);
        }

        Set<Direction> spareTile1Entrances = board.getSpareTile().getEntrances();
        List<Direction> rotatedEntrances1 = rotateEntrances(spareTile1Entrances, push1Rotations);


        // Virtual spare tile for first push
        Tile virtualSpareTile1 = new Tile(
                board.getSpareTile().getShape(),
                rotatedEntrances1,
                board.getSpareTile().getTreasure(),
                board.getSpareTile().getBonus(),
                false
        );

        // spareTileAfterPush1 is Tile that gets pushed out
        Tile spareTileAfterPush1 = getTilePushedOut(board, push1Index, push1Direction);

        Set<Direction> spareTile2Entrances = spareTileAfterPush1.getEntrances();
        List<Direction> rotatedEntrances2 = rotateEntrances(spareTile2Entrances, push2Rotations);


        // Create virtual spare tile for second push
        Tile virtualSpareTile2 = new Tile(
                spareTileAfterPush1.getShape(),
                rotatedEntrances2,
                spareTileAfterPush1.getTreasure(),
                spareTileAfterPush1.getBonus(),
                false
        );

        List<Coordinates> result = aStarAfterTwoPushes(
                board,
                push1Index, push1Direction, virtualSpareTile1,
                push2Index, push2Direction, virtualSpareTile2,
                start, target
        );

        return result;
    }


    /**
     * Computes the set of all positions reachable from {@code start} after a virtual push.
     * <p>
     * The method constructs a virtual spare tile from {@code spareTileEntrances} and performs a BFS traversal
     * over the virtual post-push board state, using the same neighbor rules as pathfinding (reciprocal entrances).
     * The original {@link Board} is not modified.
     * </p>
     *
     * @param board the original board state (not modified)
     * @param pushIndex the virtual push index
     * @param pushDirection the virtual push direction
     * @param spareTileEntrances entrances to use for the virtual spare tile (after rotation)
     * @param start starting coordinate in the virtual state
     * @return all reachable coordinates in the virtual post-push state (empty set on invalid input)
     */
    public Set<Coordinates> getReachablePositionsAfterVirtualPush(
            Board board,
            int pushIndex,
            Direction pushDirection,
            List<Direction> spareTileEntrances,
            Coordinates start
    ) {
        if (board == null || start == null) {
            return Collections.emptySet();
        }

        Tile virtualSpareTile = new Tile(
                board.getSpareTile().getShape(),
                spareTileEntrances,
                board.getSpareTile().getTreasure(),
                board.getSpareTile().getBonus(),
                false
        );

        int rows = board.getRows();
        int cols = board.getCols();

        Set<Coordinates> visited = new HashSet<>();
        ArrayDeque<Coordinates> q = new ArrayDeque<>();

        visited.add(start);
        q.add(start);

        while (!q.isEmpty()) {
            Coordinates cur = q.poll();

            for (Coordinates n : getValidNeighborsVirtual(
                    board, pushIndex, pushDirection, virtualSpareTile, cur, rows, cols
            )) {
                if (visited.add(n)) {
                    q.add(n);
                }
            }
        }

        return visited;
    }


    /**
     * Rotates a set of entrances by a given number of 90-degree clockwise rotations.
     *
     * @param originalEntrances the original set of entrances
     * @param rotations number of 90-degree clockwise rotations (0-3)
     * @return list of rotated entrances
     */
    private List<Direction> rotateEntrances(Set<Direction> originalEntrances, int rotations) {
        List<Direction> result = new ArrayList<>(originalEntrances);

        // Normalize rotations to 0-3 range
        rotations = rotations % 4;
        if (rotations < 0) {
            rotations += 4;
        }

        // Apply rotations
        for (int i = 0; i < rotations; i++) {
            List<Direction> temp = new ArrayList<>();
            for (Direction dir : result) {
                temp.add(rotateDirectionClockwise(dir));
            }
            result = temp;
        }

        return result;
    }

    /**
     * Rotates a direction 90 degrees clockwise.
     *
     * @param dir the direction to rotate
     * @return the rotated direction
     */
    private Direction rotateDirectionClockwise(Direction dir) {
        switch (dir) {
            case UP:
                return Direction.RIGHT;
            case RIGHT:
                return Direction.DOWN;
            case DOWN:
                return Direction.LEFT;
            case LEFT:
                return Direction.UP;
            default:
                throw new IllegalArgumentException("Invalid direction: " + dir);
        }
    }


    /**
     * Returns the tile that would be pushed out of the board by the given push operation.
     * <p>
     * This tile becomes the new spare tile after executing the push. The tile is selected from the far end of the
     * affected row/column opposite the insertion side.
     * </p>
     *
     * @param board the board
     * @param pushIndex the push index (row for LEFT/RIGHT, column for UP/DOWN)
     * @param pushDirection the push direction
     * @return the tile that would be pushed out
     * @throws IllegalArgumentException if {@code pushDirection} is not a valid push direction
     */
    private Tile getTilePushedOut(Board board, int pushIndex, Direction pushDirection) {
        Tile[][] tiles = board.getTiles();
        int rows = board.getRows();
        int cols = board.getCols();

        switch (pushDirection) {
            case RIGHT:
                return tiles[pushIndex][cols - 1];

            case LEFT:
                return tiles[pushIndex][0];

            case DOWN:
                return tiles[rows - 1][pushIndex];

            case UP:
                return tiles[0][pushIndex];

            default:
                throw new IllegalArgumentException("Invalid push direction: " + pushDirection);
        }
    }


    /**
     * Performs A* search on a virtual board state produced by applying two virtual pushes.
     * <p>
     * Neighbor generation is evaluated against the tile layout after both pushes via
     * {@link #getValidNeighborsAfterTwoPushes(Board, int, Direction, Tile, int, Direction, Tile, Coordinates, int, int)}.
     * </p>
     *
     * @param board the original board state (not modified)
     * @param push1Index first virtual push index
     * @param push1Direction first virtual push direction
     * @param virtualSpareTile1 virtual spare tile inserted by the first push
     * @param push2Index second virtual push index
     * @param push2Direction second virtual push direction
     * @param virtualSpareTile2 virtual spare tile inserted by the second push
     * @param start starting coordinate after both pushes
     * @param target target coordinate after both pushes
     * @return path from {@code start} to {@code target}, or an empty list if no path exists
     */
    private List<Coordinates> aStarAfterTwoPushes(
            Board board,
            int push1Index,
            Direction push1Direction,
            Tile virtualSpareTile1,
            int push2Index,
            Direction push2Direction,
            Tile virtualSpareTile2,
            Coordinates start,
            Coordinates target) {

        int rows = board.getRows();
        int cols = board.getCols();

        PriorityQueue<Node> openSet = new PriorityQueue<>(Comparator.comparingInt(n -> n.fScore));
        Map<Coordinates, Coordinates> cameFrom = new HashMap<>();
        Map<Coordinates, Integer> gScore = new HashMap<>();
        Set<Coordinates> closedSet = new HashSet<>();

        int h = manhattanDistance(start, target);
        openSet.offer(new Node(start, 0, h));
        gScore.put(start, 0);

        while (!openSet.isEmpty()) {
            Node current = openSet.poll();
            Coordinates currentCoords = current.coordinates;

            if (currentCoords.equals(target)) {
                return reconstructPath(cameFrom, target);
            }

            if (closedSet.contains(currentCoords)) {
                continue;
            }
            closedSet.add(currentCoords);

            int currentGScore = gScore.get(currentCoords);

            // Get neighbors considering both virtual pushes
            for (Coordinates neighbor : getValidNeighborsAfterTwoPushes(
                    board,
                    push1Index, push1Direction, virtualSpareTile1,
                    push2Index, push2Direction, virtualSpareTile2,
                    currentCoords, rows, cols)) {

                if (closedSet.contains(neighbor)) {
                    continue;
                }

                int tentativeGScore = currentGScore + 1;
                int neighborGScore = gScore.getOrDefault(neighbor, Integer.MAX_VALUE);

                if (tentativeGScore < neighborGScore) {
                    cameFrom.put(neighbor, currentCoords);
                    gScore.put(neighbor, tentativeGScore);
                    int fScore = tentativeGScore + manhattanDistance(neighbor, target);
                    openSet.offer(new Node(neighbor, tentativeGScore, fScore));
                }
            }
        }

        return Collections.emptyList();
    }


    /**
     * Computes all valid neighbor coordinates from {@code current} after two virtual pushes.
     * <p>
     * The method resolves both the current tile and each neighbor tile in the virtual state (after both pushes)
     * and only returns neighbors where entrances are reciprocal between adjacent tiles.
     * </p>
     *
     * @param board the original board state
     * @param push1Index first push index
     * @param push1Direction first push direction
     * @param virtualSpareTile1 spare tile inserted by push #1
     * @param push2Index second push index
     * @param push2Direction second push direction
     * @param virtualSpareTile2 spare tile inserted by push #2
     * @param current current coordinate
     * @param rows board row count
     * @param cols board column count
     * @return list of reachable neighbor coordinates (may be empty)
     */
    private List<Coordinates> getValidNeighborsAfterTwoPushes(
            Board board,
            int push1Index,
            Direction push1Direction,
            Tile virtualSpareTile1,
            int push2Index,
            Direction push2Direction,
            Tile virtualSpareTile2,
            Coordinates current,
            int rows,
            int cols) {

        List<Coordinates> neighbors = new ArrayList<>();
        int column = current.column();
        int row = current.row();

        // Get the tile at current position after both pushes
        Tile currentTile = getVirtualTileAfterTwoPushes(
                board,
                push1Index, push1Direction, virtualSpareTile1,
                push2Index, push2Direction, virtualSpareTile2,
                row, column
        );

        if (currentTile == null || currentTile.getEntrances() == null) {
            return neighbors;
        }

        Set<Direction> currentEntrances = currentTile.getEntrances();

        // Check UP
        if (currentEntrances.contains(Direction.UP) && row > 0) {
            Coordinates neighbor = new Coordinates(row - 1, column);
            Tile neighborTile = getVirtualTileAfterTwoPushes(
                    board,
                    push1Index, push1Direction, virtualSpareTile1,
                    push2Index, push2Direction, virtualSpareTile2,
                    row - 1, column
            );
            if (neighborTile != null && neighborTile.getEntrances() != null
                    && neighborTile.getEntrances().contains(Direction.DOWN)) {
                neighbors.add(neighbor);
            }
        }

        // Check DOWN
        if (currentEntrances.contains(Direction.DOWN) && row < rows - 1) {
            Coordinates neighbor = new Coordinates(row + 1, column);
            Tile neighborTile = getVirtualTileAfterTwoPushes(
                    board,
                    push1Index, push1Direction, virtualSpareTile1,
                    push2Index, push2Direction, virtualSpareTile2,
                    row + 1, column
            );
            if (neighborTile != null && neighborTile.getEntrances() != null
                    && neighborTile.getEntrances().contains(Direction.UP)) {
                neighbors.add(neighbor);
            }
        }

        // Check LEFT
        if (currentEntrances.contains(Direction.LEFT) && column > 0) {
            Coordinates neighbor = new Coordinates(row, column - 1);
            Tile neighborTile = getVirtualTileAfterTwoPushes(
                    board,
                    push1Index, push1Direction, virtualSpareTile1,
                    push2Index, push2Direction, virtualSpareTile2,
                    row, column - 1
            );
            if (neighborTile != null && neighborTile.getEntrances() != null
                    && neighborTile.getEntrances().contains(Direction.RIGHT)) {
                neighbors.add(neighbor);
            }
        }

        // Check RIGHT
        if (currentEntrances.contains(Direction.RIGHT) && column < cols - 1) {
            Coordinates neighbor = new Coordinates(row, column + 1);
            Tile neighborTile = getVirtualTileAfterTwoPushes(
                    board,
                    push1Index, push1Direction, virtualSpareTile1,
                    push2Index, push2Direction, virtualSpareTile2,
                    row, column + 1
            );
            if (neighborTile != null && neighborTile.getEntrances() != null
                    && neighborTile.getEntrances().contains(Direction.LEFT)) {
                neighbors.add(neighbor);
            }
        }

        return neighbors;
    }


    /**
     * Resolves the tile that would appear at {@code (row, column)} after applying two virtual pushes.
     * <p>
     * The method evaluates the second push first (insertion point and inverse mapping back to the board state
     * before push #2), and then evaluates the first push on the intermediate coordinate (insertion point and
     * inverse mapping back to the original board). The resulting coordinate is used to return a tile from the
     * original board, unless one of the insertion points applies (in which case the corresponding virtual spare
     * tile is returned).
     * </p>
     *
     * @param board the original board
     * @param push1Index first push index
     * @param push1Direction first push direction
     * @param virtualSpareTile1 spare tile inserted by push #1
     * @param push2Index second push index
     * @param push2Direction second push direction
     * @param virtualSpareTile2 spare tile inserted by push #2
     * @param row requested row after both pushes
     * @param column requested column after both pushes
     * @return the tile at {@code (row, column)} in the virtual state after both pushes
     */
    private Tile getVirtualTileAfterTwoPushes(
            Board board,
            int push1Index,
            Direction push1Direction,
            Tile virtualSpareTile1,
            int push2Index,
            Direction push2Direction,
            Tile virtualSpareTile2,
            int row,
            int column
    ) {
        int rows = board.getRows();
        int cols = board.getCols();

        if (isInsertionPoint(row, column, push2Index, push2Direction, rows, cols)) {
            return virtualSpareTile2;
        }

        Coordinates beforePush2 = new Coordinates(row, column);

        if (isAffectedByPush(row, column, push2Index, push2Direction)) {
            beforePush2 = getSourceBeforePush(row, column, push2Index, push2Direction, rows, cols);
        }


        if (isInsertionPoint(beforePush2.row(), beforePush2.column(), push1Index, push1Direction, rows, cols)) {
            return virtualSpareTile1;
        }

        Coordinates beforePush1 = beforePush2;

        if (isAffectedByPush(beforePush2.row(), beforePush2.column(), push1Index, push1Direction)) {
            beforePush1 = getSourceBeforePush(
                    beforePush2.row(), beforePush2.column(),
                    push1Index, push1Direction, rows, cols
            );
        }

        return board.getTiles()[beforePush1.row()][beforePush1.column()];
    }


    /**
     * Checks whether the position {@code (row, column)} is affected by the given push.
     * <p>
     * For LEFT/RIGHT pushes, the affected positions are the entire pushed row.
     * For UP/DOWN pushes, the affected positions are the entire pushed column.
     * </p>
     *
     * @param row row index
     * @param column column index
     * @param pushIndex pushed row/column index
     * @param pushDirection push direction
     * @return {@code true} if the position is shifted by the push, otherwise {@code false}
     */
    private boolean isAffectedByPush(int row, int column, int pushIndex, Direction pushDirection) {
        switch (pushDirection) {
            case RIGHT:
            case LEFT:
                return row == pushIndex;
            case DOWN:
            case UP:
                return column == pushIndex;
        }
        return false;
    }


    /**
     * Checks whether {@code (row, column)} is the insertion point of the spare tile for the given push.
     *
     * @param row row index
     * @param column column index
     * @param pushIndex pushed row/column index
     * @param pushDirection push direction
     * @param rows board row count
     * @param cols board column count
     * @return {@code true} if the coordinate is the spare-tile insertion point for the push, otherwise {@code false}
     */
    private boolean isInsertionPoint(
            int row, int column,
            int pushIndex,
            Direction pushDirection,
            int rows, int cols) {

        switch (pushDirection) {
            case RIGHT:
                return row == pushIndex && column == 0;
            case LEFT:
                return row == pushIndex && column == cols - 1;
            case DOWN:
                return column == pushIndex && row == 0;
            case UP:
                return column == pushIndex && row == rows - 1;
        }
        return false;
    }


    /**
     * Computes the source coordinate in the pre-push board that ends up at {@code (row, column)} after the push.
     * <p>
     * This is the inverse mapping of the push shift (including wrap-around) and is used to resolve tiles in a
     * virtual post-push view without modifying the board.
     * </p>
     *
     * @param row row index after the push
     * @param column column index after the push
     * @param pushIndex pushed row/column index
     * @param pushDirection push direction
     * @param rows board row count
     * @param cols board column count
     * @return the coordinate in the pre-push board that maps to {@code (row, column)} after the push
     */
    private Coordinates getSourceBeforePush(
            int row, int column,
            int pushIndex,
            Direction pushDirection,
            int rows, int cols) {

        switch (pushDirection) {
            case RIGHT:
                if (row == pushIndex) {
                    return new Coordinates(row,(column - 1 + cols) % cols);
                }
                break;
            case LEFT:
                if (row == pushIndex) {
                    return new Coordinates(row,(column + 1) % cols);
                }
                break;
            case DOWN:
                if (column == pushIndex) {
                    return new Coordinates( (row - 1 + rows) % rows, column);
                }
                break;
            case UP:
                if (column == pushIndex) {
                    return new Coordinates((row + 1) % rows, column);
                }
                break;
        }
        return new Coordinates(row, column);
    }


}
