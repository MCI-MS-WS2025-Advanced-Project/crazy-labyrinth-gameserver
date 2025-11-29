package mci.dibse.crazylabyrinth.gameserver.idea.domain.factory;

import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.Board;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.enums.TileShape;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.Bonus;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.Direction;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class BoardFactory {

    private static final int L_TILE_COUNT = 15;
    private static final int T_TILE_COUNT = 6;
    private static final int I_TILE_COUNT = 13;

    private final Random random = new Random();

    /**
     * Creates a Board with specific dimensions and places the provided assets onto the movable tiles.
     * * @param rows Board height
     * @param cols Board width
     * @param treasures The list of treasures to be placed physically on the board tiles.
     * @param bonuses The list of bonuses to be placed physically on the board tiles.
     */
    public Board createBoard(int rows, int cols, List<Treasure> treasures, List<Bonus> bonuses) {
        Tile[][] tiles = new Tile[rows][cols];

        // 1. Prepare Asset Decks (Queue for distribution)
        Queue<Treasure> treasureDeck = new LinkedList<>(treasures);
        Queue<Bonus> bonusDeck = new LinkedList<>(bonuses);

        // 2. Identify and Create Fixed Tiles
        // Fixed tiles are static and usually do not hold treasures in the classic rules,
        // but this logic can be adjusted if needed.
        int fixedCount = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (isFixedPosition(r, c)) {
                    tiles[r][c] = createFixedTile(r, c, rows, cols);
                    fixedCount++;
                }
            }
        }

        // 3. Create Movable Tiles (The "Deck" of tiles to be dealt)
        // We need (Total Spots - Fixed Spots) + 1 Spare Tile
        int totalMovableNeeded = (rows * cols) - fixedCount + 1;
        LinkedList<Tile> movableDeck = new LinkedList<>();

        for (int i = 0; i < totalMovableNeeded; i++) {
            // A. Poll next available asset
            Treasure t = treasureDeck.poll(); // Returns null if empty
            Bonus b = (t == null) ? bonusDeck.poll() : null; // Only add bonus if tile has no treasure

            // B. Create immutable tile
            movableDeck.add(createRandomMovableTile(t, b));
        }

        // 4. Shuffle the movable tiles
        Collections.shuffle(movableDeck);

        // 5. Fill the empty spots on the board
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (!isFixedPosition(r, c)) {
                    tiles[r][c] = movableDeck.poll();
                }
            }
        }

        // 6. The last remaining tile is the Spare Tile
        Tile spare = movableDeck.poll();
        if (spare == null) throw new IllegalStateException("Math error: Not enough tiles generated");

        return new Board(tiles, spare);
    }

    // ==========================================
    // === Internal Helper Methods            ===
    // ==========================================

    private boolean isFixedPosition(int r, int c) {
        // Even rows and even columns are fixed (0,0), (0,2), (2,2), etc.
        return r % 2 == 0 && c % 2 == 0;
    }

    private Tile createRandomMovableTile(Treasure treasure, Bonus bonus) {
        // 1. Pick Shape
        TileShape shape = getRandomShapeType();

        // 2. Pick Random Valid Orientation
        List<Set<Direction>> options = shape.getValidPermutations();
        Set<Direction> orientation = options.get(random.nextInt(options.size()));

        // 3. Create (isFixed = false)
        return new Tile(shape, new ArrayList<>(orientation), treasure, bonus, false);
    }

    private Tile createFixedTile(int r, int c, int rows, int cols) {
        TileShape shape;
        Set<Direction> orientation;

        boolean isTop = (r == 0), isBottom = (r == rows - 1);
        boolean isLeft = (c == 0), isRight = (c == cols - 1);

        // --- 1. Corners (L-Shapes) ---
        if (isTop && isLeft) { shape = TileShape.L_SHAPE; orientation = Set.of(Direction.DOWN, Direction.RIGHT); }
        else if (isTop && isRight) { shape = TileShape.L_SHAPE; orientation = Set.of(Direction.DOWN, Direction.LEFT); }
        else if (isBottom && isLeft) { shape = TileShape.L_SHAPE; orientation = Set.of(Direction.UP, Direction.RIGHT); }
        else if (isBottom && isRight) { shape = TileShape.L_SHAPE; orientation = Set.of(Direction.UP, Direction.LEFT); }

        // --- 2. Edges (T-Shapes Pointing Inward) ---
        else if (isTop) { shape = TileShape.T_SHAPE; orientation = Set.of(Direction.RIGHT, Direction.DOWN, Direction.LEFT); }
        else if (isBottom) { shape = TileShape.T_SHAPE; orientation = Set.of(Direction.RIGHT, Direction.UP, Direction.LEFT); }
        else if (isLeft) { shape = TileShape.T_SHAPE; orientation = Set.of(Direction.UP, Direction.RIGHT, Direction.DOWN); }
        else if (isRight) { shape = TileShape.T_SHAPE; orientation = Set.of(Direction.UP, Direction.LEFT, Direction.DOWN); }

        // --- 3. Middle Fixed Points (T-Shapes) ---
        else { shape = TileShape.T_SHAPE; orientation = Set.of(Direction.RIGHT, Direction.DOWN, Direction.LEFT); }

        // Create (isFixed = true)
        return new Tile(shape, new ArrayList<>(orientation), null, null, true);
    }

    private TileShape getRandomShapeType() {
        int total = L_TILE_COUNT + T_TILE_COUNT + I_TILE_COUNT;
        int roll = random.nextInt(total);
        if (roll < L_TILE_COUNT) return TileShape.L_SHAPE;
        else if (roll < L_TILE_COUNT + T_TILE_COUNT) return TileShape.T_SHAPE;
        else return TileShape.I_SHAPE;
    }
}