package mci.dibse.crazylabyrinth.gameserver.idea.domain.factory;

import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.Board;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.enums.TileShape;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.Bonus;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.Direction;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Factory for creating Crazy Labyrinth game boards with fixed and movable tiles.
 * <p>
 * Handles asset distribution, tile generation, and board initialization logic.
 * </p>
 */
@Component
public class BoardFactory {
    /** Number of L-shaped tiles to generate. */
    private static final int L_TILE_COUNT = 15;
    /** Number of T-shaped tiles to generate. */
    private static final int T_TILE_COUNT = 6;
    /** Number of I-shaped tiles to generate. */
    private static final int I_TILE_COUNT = 13;

    /** Random generator for tile orientation and shape selection. */
    private final Random random = new Random();

    /**
     * Creates a Board with specific dimensions and places the provided assets onto the movable tiles.
     * @param rows Board height
     * @param cols Board width
     * @param treasures The list of treasures to be placed physically on the board tiles.
     * @param bonuses The list of bonuses to be placed physically on the board tiles.
     * @return the initialized Board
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
     * Determines if a board position is fixed (not movable).
     * @param r row index
     * @param c column index
     * @return true if the position is fixed, false otherwise
     */
    private boolean isFixedPosition(int r, int c) {
        return r % 2 == 0 && c % 2 == 0;
    }

    /**
     * Creates a random movable tile with a random shape and orientation.
     * @param treasure the treasure to place on the tile (nullable)
     * @param bonus the bonus to place on the tile (nullable)
     * @return the created movable Tile
     */
    private Tile createRandomMovableTile(Treasure treasure, Bonus bonus) {
        TileShape shape = getRandomShapeType();
        List<Set<Direction>> options = shape.getValidPermutations();
        Set<Direction> orientation = options.get(random.nextInt(options.size()));
        return new Tile(shape, new ArrayList<>(orientation), treasure, bonus, false);
    }

    /**
     * Creates a fixed tile for a specific board position.
     * @param r row index
     * @param c column index
     * @param rows total number of rows
     * @param cols total number of columns
     * @return the created fixed Tile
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
     * Randomly selects a tile shape type based on configured counts.
     * @return the selected TileShape
     */
    private TileShape getRandomShapeType() {
        int total = L_TILE_COUNT + T_TILE_COUNT + I_TILE_COUNT;
        int roll = random.nextInt(total);
        if (roll < L_TILE_COUNT) return TileShape.L_SHAPE;
        else if (roll < L_TILE_COUNT + T_TILE_COUNT) return TileShape.T_SHAPE;
        else return TileShape.I_SHAPE;
    }
}