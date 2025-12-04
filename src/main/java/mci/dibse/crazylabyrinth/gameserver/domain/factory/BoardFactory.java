package mci.dibse.crazylabyrinth.gameserver.domain.factory;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Board;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.TileShape;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Bonus;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Factory for creating and initializing game boards for the Crazy Labyrinth game.
 * <p>
 * Handles generation of tiles with appropriate shapes and orientations, placement of
 * treasures and bonuses on tiles, and arrangement of fixed corner/edge tiles versus
 * movable tiles in the center. Creates both the main board and the spare tile.
 * </p>
 */
@Component
public class BoardFactory {
    /**
     * Number of L-shaped tiles to generate for the game.
     */
    private static final int L_TILE_COUNT = 15;

    /**
     * Number of T-shaped tiles to generate for the game.
     */
    private static final int T_TILE_COUNT = 6;

    /**
     * Number of I-shaped tiles to generate for the game.
     */
    private static final int I_TILE_COUNT = 13;

    /**
     * Random number generator for tile shape and orientation selection.
     */
    private final Random random = new Random();

    /**
     * Creates a fully initialized game board with the specified dimensions and content.
     * <p>
     * Generates tiles with appropriate shapes and orientations, places fixed tiles at
     * corners and edges, populates movable tiles randomly, and distributes treasures and bonuses.
     * </p>
     * @param rows the number of rows in the board
     * @param cols the number of columns in the board
     * @param treasures the treasures to place on tiles throughout the board
     * @param bonuses the bonuses to place on tiles throughout the board
     * @return the initialized game board with a spare tile
     */
    public Board createBoard(int rows, int cols, List<Treasure> treasures, List<Bonus> bonuses) {
        Tile[][] tiles = new Tile[rows][cols];
        Queue<Treasure> treasureDeck = new LinkedList<>(treasures);
        Queue<Bonus> bonusDeck = new LinkedList<>(bonuses);
        int fixedCount = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (isFixedPosition(r, c)) {
                    tiles[r][c] = createFixedTile(r, c, rows, cols);
                    fixedCount++;
                }
            }
        }
        int totalMovableNeeded = (rows * cols) - fixedCount + 1;
        LinkedList<Tile> movableDeck = new LinkedList<>();
        for (int i = 0; i < totalMovableNeeded; i++) {
            Treasure t = treasureDeck.poll();
            Bonus b = (t == null) ? bonusDeck.poll() : null;
            movableDeck.add(createRandomMovableTile(t, b));
        }
        Collections.shuffle(movableDeck);
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (!isFixedPosition(r, c)) {
                    tiles[r][c] = movableDeck.poll();
                }
            }
        }
        Tile spare = movableDeck.poll();
        if (spare == null) throw new IllegalStateException("Math error: Not enough tiles generated");
        return new Board(tiles, spare);
    }

    /**
     * Checks if a board position is fixed (corner or edge) and immovable.
     * <p>
     * Fixed positions are at even row and column indices (0, 2, 4, ...).
     * </p>
     * @param r the row index
     * @param c the column index
     * @return true if the position is fixed, false if it is movable
     */
    private boolean isFixedPosition(int r, int c) {
        return r % 2 == 0 && c % 2 == 0;
    }

    /**
     * Creates a random movable tile with optional treasure or bonus.
     * <p>
     * Selects a random shape and valid orientation, then creates the tile
     * with the specified treasure or bonus, or neither if both are null.
     * </p>
     * @param treasure the treasure to place on the tile, or null
     * @param bonus the bonus to place on the tile, or null
     * @return a new movable tile with random shape and orientation
     */
    private Tile createRandomMovableTile(Treasure treasure, Bonus bonus) {
        TileShape shape = getRandomShapeType();
        List<Set<Direction>> options = shape.getValidPermutations();
        Set<Direction> orientation = options.get(random.nextInt(options.size()));
        return new Tile(shape, new ArrayList<>(orientation), treasure, bonus, false);
    }

    /**
     * Creates a fixed tile for a specific position on the board.
     * <p>
     * Fixed tiles are placed at corners and edges of the board with appropriate
     * shapes (L-tiles at corners, T-tiles at edges) and fixed orientations that point
     * toward the center of the board.
     * </p>
     * @param r the row index
     * @param c the column index
     * @param rows the total number of rows in the board
     * @param cols the total number of columns in the board
     * @return a fixed tile for the specified position
     */
    private Tile createFixedTile(int r, int c, int rows, int cols) {
        TileShape shape;
        Set<Direction> orientation;
        boolean isTop = (r == 0), isBottom = (r == rows - 1);
        boolean isLeft = (c == 0), isRight = (c == cols - 1);
        if (isTop && isLeft) { shape = TileShape.L_SHAPE; orientation = Set.of(Direction.DOWN, Direction.RIGHT); }
        else if (isTop && isRight) { shape = TileShape.L_SHAPE; orientation = Set.of(Direction.DOWN, Direction.LEFT); }
        else if (isBottom && isLeft) { shape = TileShape.L_SHAPE; orientation = Set.of(Direction.UP, Direction.RIGHT); }
        else if (isBottom && isRight) { shape = TileShape.L_SHAPE; orientation = Set.of(Direction.UP, Direction.LEFT); }
        else if (isTop) { shape = TileShape.T_SHAPE; orientation = Set.of(Direction.RIGHT, Direction.DOWN, Direction.LEFT); }
        else if (isBottom) { shape = TileShape.T_SHAPE; orientation = Set.of(Direction.RIGHT, Direction.UP, Direction.LEFT); }
        else if (isLeft) { shape = TileShape.T_SHAPE; orientation = Set.of(Direction.UP, Direction.RIGHT, Direction.DOWN); }
        else if (isRight) { shape = TileShape.T_SHAPE; orientation = Set.of(Direction.UP, Direction.LEFT, Direction.DOWN); }
        else { shape = TileShape.T_SHAPE; orientation = Set.of(Direction.RIGHT, Direction.DOWN, Direction.LEFT); }
        return new Tile(shape, new ArrayList<>(orientation), null, null, true);
    }

    /**
     * Randomly selects a tile shape based on predefined distribution counts.
     * <p>
     * Uses weighted selection to return L-shaped, T-shaped, or I-shaped tiles
     * in proportions defined by the tile count constants.
     * </p>
     * @return a randomly selected tile shape
     */
    private TileShape getRandomShapeType() {
        int total = L_TILE_COUNT + T_TILE_COUNT + I_TILE_COUNT;
        int roll = random.nextInt(total);
        if (roll < L_TILE_COUNT) return TileShape.L_SHAPE;
        else if (roll < L_TILE_COUNT + T_TILE_COUNT) return TileShape.T_SHAPE;
        else return TileShape.I_SHAPE;
    }
}