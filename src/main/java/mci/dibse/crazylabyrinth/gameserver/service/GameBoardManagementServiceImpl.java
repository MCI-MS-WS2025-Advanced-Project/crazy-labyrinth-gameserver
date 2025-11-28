package mci.dibse.crazylabyrinth.gameserver.service;

import java.util.*;
import mci.dibse.crazylabyrinth.gameserver.model.Bonus;
import mci.dibse.crazylabyrinth.gameserver.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.model.GameBoard;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerState;
import mci.dibse.crazylabyrinth.gameserver.model.PushActionInfo;
import mci.dibse.crazylabyrinth.gameserver.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.model.enums.Direction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Implementation of GameBoardManagementService responsible for all game board operations.
 * This service encapsulates all domain logic previously in GameBoard model and
 * BoardInitializationService.
 */
@Service
public class GameBoardManagementServiceImpl implements GameBoardManagementService {

    private static final Logger log = LoggerFactory.getLogger(GameBoardManagementServiceImpl.class);
    private final Random random = new Random();

    // Tile type distributions (roughly matching the original game)
    private static final int L_TILE_COUNT = 15; // L-shaped corners
    private static final int T_TILE_COUNT = 6; // T-shaped junctions
    private static final int I_TILE_COUNT = 13; // Straight paths

    @Override
    public GameBoard initializeBoard(
            int rows, int cols, int treasureCardCount, int totalBonusCount) {
        log.info(
                "Initializing {}x{} board with {} treasures and {} bonuses",
                rows,
                cols,
                treasureCardCount,
                totalBonusCount);

        Tile[][] tiles = new Tile[rows][cols];

        // Generate treasures and bonuses
        List<Treasure> treasures = generateTreasures(treasureCardCount);
        List<Bonus> bonuses = generateBonuses(totalBonusCount);

        // Shuffle for random distribution
        Collections.shuffle(treasures);
        Collections.shuffle(bonuses);

        // Track moveable tile positions for placing treasures and bonuses
        List<Position> moveableTilePositions = new ArrayList<>();

        // Initialize tiles
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (isFixedTilePosition(row, col)) {
                    // Fixed tiles at corners and every 2 tiles forming a + pattern
                    tiles[row][col] = createFixedTile(row, col, rows, cols);
                } else {
                    // Moveable tiles
                    tiles[row][col] = createRandomTile();
                    moveableTilePositions.add(new Position(row, col));
                }
            }
        }

        // Distribute treasures on moveable tiles
        Collections.shuffle(moveableTilePositions);
        for (int i = 0; i < Math.min(treasures.size(), moveableTilePositions.size()); i++) {
            Position pos = moveableTilePositions.get(i);
            tiles[pos.row][pos.col].setTreasure(treasures.get(i));
        }

        // Distribute bonuses on moveable tiles (avoid tiles with treasures)
        int bonusIndex = 0;
        for (int i = treasures.size();
                i < moveableTilePositions.size() && bonusIndex < bonuses.size();
                i++) {
            Position pos = moveableTilePositions.get(i);
            tiles[pos.row][pos.col].setBonus(bonuses.get(bonusIndex++));
        }

        // Create spare tile (one extra moveable tile not on the board)
        Tile spareTile = createRandomTile();

        GameBoard board = new GameBoard(rows, cols, tiles, spareTile, null);

        log.info(
                "Board initialized with {} fixed tiles and {} moveable tiles",
                countFixedTiles(rows, cols),
                moveableTilePositions.size());

        return board;
    }

    @Override
    public List<Treasure> generateTreasures(int count) {
        List<Treasure> treasures = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            treasures.add(new Treasure(i + 1, "Treasure-" + (i + 1)));
        }
        return treasures;
    }

    @Override
    public Tile createRandomTile() {
        List<Direction> entrances = generateRandomEntrances();
        return new Tile(entrances, null, null, false);
    }

    @Override
    public Tile pushTile(
            GameBoard board,
            int rowOrColIndex,
            Direction direction,
            List<Direction> tileEntrances,
            List<PlayerState> playerStates,
            PlayerStateManagementService playerStateManagementService) {

        Tile spareTile = board.getSpareTile();
        Tile[][] tiles = board.getTiles();
        int rows = board.getRows();
        int cols = board.getCols();

        // Update spare tile entrances
        spareTile.setEntrances(tileEntrances);

        Tile newSpareTile = null;

        switch (direction) {
            case RIGHT:
                newSpareTile = pushRowRight(tiles, rowOrColIndex, cols, spareTile);
                updatePlayerPositionsAfterHorizontalPush(
                        playerStates,
                        rowOrColIndex,
                        true,
                        cols,
                        rows,
                        playerStateManagementService);
                break;

            case LEFT:
                newSpareTile = pushRowLeft(tiles, rowOrColIndex, cols, spareTile);
                updatePlayerPositionsAfterHorizontalPush(
                        playerStates,
                        rowOrColIndex,
                        false,
                        cols,
                        rows,
                        playerStateManagementService);
                break;

            case DOWN:
                newSpareTile = pushColumnDown(tiles, rowOrColIndex, rows, spareTile);
                updatePlayerPositionsAfterVerticalPush(
                        playerStates,
                        rowOrColIndex,
                        true,
                        rows,
                        cols,
                        playerStateManagementService);
                break;

            case UP:
                newSpareTile = pushColumnUp(tiles, rowOrColIndex, rows, spareTile);
                updatePlayerPositionsAfterVerticalPush(
                        playerStates,
                        rowOrColIndex,
                        false,
                        rows,
                        cols,
                        playerStateManagementService);
                break;
        }

        board.setSpareTile(newSpareTile);
        board.setLastPush(new PushActionInfo(rowOrColIndex, direction));

        return newSpareTile;
    }

    @Override
    public List<Treasure> getAllTreasures(GameBoard board) {
        List<Treasure> allTreasures = new ArrayList<>();
        Tile[][] tiles = board.getTiles();
        int rows = board.getRows();
        int cols = board.getCols();

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                Tile tile = tiles[row][col];
                if (tile.getTreasure() != null) {
                    allTreasures.add(tile.getTreasure());
                }
            }
        }
        return allTreasures;
    }

    @Override
    public Tile getTileAt(GameBoard board, Coordinates coordinates) {
        return board.getTiles()[coordinates.getY()][coordinates.getX()];
    }

    @Override
    public boolean isValidPushLocation(
            int rowOrColIndex, Direction direction, int boardRows, int boardCols) {
        switch (direction) {
            case LEFT:
            case RIGHT:
                return rowOrColIndex >= 0 && rowOrColIndex < boardRows && rowOrColIndex % 2 == 1;
            case UP:
            case DOWN:
                return rowOrColIndex >= 0 && rowOrColIndex < boardCols && rowOrColIndex % 2 == 1;
            default:
                return false;
        }
    }

    @Override
    public boolean isFixedTilePosition(int row, int col) {
        // Fixed tiles at positions where both row and col are even
        return row % 2 == 0 && col % 2 == 0;
    }

    // Private helper methods

    /**
     * Push a row to the right.
     */
    private Tile pushRowRight(Tile[][] tiles, int row, int cols, Tile spareTile) {
        Tile pushed = tiles[row][cols - 1];
        for (int col = cols - 1; col > 0; col--) {
            tiles[row][col] = tiles[row][col - 1];
        }
        tiles[row][0] = spareTile;
        return pushed;
    }

    /**
     * Push a row to the left.
     */
    private Tile pushRowLeft(Tile[][] tiles, int row, int cols, Tile spareTile) {
        Tile pushed = tiles[row][0];
        for (int col = 0; col < cols - 1; col++) {
            tiles[row][col] = tiles[row][col + 1];
        }
        tiles[row][cols - 1] = spareTile;
        return pushed;
    }

    /**
     * Push a column down.
     */
    private Tile pushColumnDown(Tile[][] tiles, int col, int rows, Tile spareTile) {
        Tile pushed = tiles[rows - 1][col];
        for (int row = rows - 1; row > 0; row--) {
            tiles[row][col] = tiles[row - 1][col];
        }
        tiles[0][col] = spareTile;
        return pushed;
    }

    /**
     * Push a column up.
     */
    private Tile pushColumnUp(Tile[][] tiles, int col, int rows, Tile spareTile) {
        Tile pushed = tiles[0][col];
        for (int row = 0; row < rows - 1; row++) {
            tiles[row][col] = tiles[row + 1][col];
        }
        tiles[rows - 1][col] = spareTile;
        return pushed;
    }

    /**
     * Update player positions after a horizontal push.
     */
    private void updatePlayerPositionsAfterHorizontalPush(
            List<PlayerState> playerStates,
            int row,
            boolean pushingRight,
            int cols,
            int rows,
            PlayerStateManagementService playerStateManagementService) {
        if (playerStates == null || playerStateManagementService == null) {
            return;
        }

        Direction direction = pushingRight ? Direction.RIGHT : Direction.LEFT;
        for (PlayerState player : playerStates) {
            Coordinates pos = player.getCurrentPosition();
            if (pos != null && pos.getY() == row) {
                playerStateManagementService.updatePlayerPositionAfterPush(
                        player, row, direction, rows, cols);
            }
        }
    }

    /**
     * Update player positions after a vertical push.
     */
    private void updatePlayerPositionsAfterVerticalPush(
            List<PlayerState> playerStates,
            int col,
            boolean pushingDown,
            int rows,
            int cols,
            PlayerStateManagementService playerStateManagementService) {
        if (playerStates == null || playerStateManagementService == null) {
            return;
        }

        Direction direction = pushingDown ? Direction.DOWN : Direction.UP;
        for (PlayerState player : playerStates) {
            Coordinates pos = player.getCurrentPosition();
            if (pos != null && pos.getX() == col) {
                playerStateManagementService.updatePlayerPositionAfterPush(
                        player, col, direction, rows, cols);
            }
        }
    }

    /**
     * Check if a position should have a fixed tile.
     * Fixed tiles are at corners and form a + pattern every 2 tiles.
     */
    private Tile createFixedTile(int row, int col, int rows, int cols) {
        List<Direction> entrances;

        boolean isTopEdge = row == 0;
        boolean isBottomEdge = row == rows - 1;
        boolean isLeftEdge = col == 0;
        boolean isRightEdge = col == cols - 1;

        // Corner tiles - L-shaped
        if (isTopEdge && isLeftEdge) {
            entrances = Arrays.asList(Direction.DOWN, Direction.RIGHT);
        } else if (isTopEdge && isRightEdge) {
            entrances = Arrays.asList(Direction.DOWN, Direction.LEFT);
        } else if (isBottomEdge && isLeftEdge) {
            entrances = Arrays.asList(Direction.UP, Direction.RIGHT);
        } else if (isBottomEdge && isRightEdge) {
            entrances = Arrays.asList(Direction.UP, Direction.LEFT);
        }
        // Edge tiles - T-shaped
        else if (isTopEdge) {
            entrances = Arrays.asList(Direction.DOWN, Direction.LEFT, Direction.RIGHT);
        } else if (isBottomEdge) {
            entrances = Arrays.asList(Direction.UP, Direction.LEFT, Direction.RIGHT);
        } else if (isLeftEdge) {
            entrances = Arrays.asList(Direction.UP, Direction.DOWN, Direction.RIGHT);
        } else if (isRightEdge) {
            entrances = Arrays.asList(Direction.UP, Direction.DOWN, Direction.LEFT);
        }
        // Center fixed tiles - can be T-shaped or + shaped
        else {
            // Use T-shaped for variety
            entrances = generateTShapedEntrances();
        }

        return new Tile(entrances, null, null, true);
    }

    /**
     * Generate random entrances for a tile.
     * Distribution: mostly L-shaped, some T-shaped, some I-shaped
     */
    private List<Direction> generateRandomEntrances() {
        int rand = random.nextInt(L_TILE_COUNT + T_TILE_COUNT + I_TILE_COUNT);

        if (rand < L_TILE_COUNT) {
            return generateLShapedEntrances();
        } else if (rand < L_TILE_COUNT + T_TILE_COUNT) {
            return generateTShapedEntrances();
        } else {
            return generateIShapedEntrances();
        }
    }

    /**
     * Generate L-shaped entrances (2 adjacent directions at 90°).
     */
    private List<Direction> generateLShapedEntrances() {
        Direction[] options = {Direction.UP, Direction.RIGHT, Direction.DOWN, Direction.LEFT};

        int startIdx = random.nextInt(4);
        return Arrays.asList(options[startIdx], options[(startIdx + 1) % 4]);
    }

    /**
     * Generate T-shaped entrances (3 directions).
     */
    private List<Direction> generateTShapedEntrances() {
        Direction[] allDirections = {Direction.UP, Direction.RIGHT, Direction.DOWN, Direction.LEFT};
        int excludeIdx = random.nextInt(4);

        List<Direction> entrances = new ArrayList<>();
        for (int i = 0; i < allDirections.length; i++) {
            if (i != excludeIdx) {
                entrances.add(allDirections[i]);
            }
        }
        return entrances;
    }

    /**
     * Generate I-shaped entrances (2 opposite directions).
     */
    private List<Direction> generateIShapedEntrances() {
        if (random.nextBoolean()) {
            return Arrays.asList(Direction.UP, Direction.DOWN);
        } else {
            return Arrays.asList(Direction.LEFT, Direction.RIGHT);
        }
    }

    /**
     * Generate bonuses for the game.
     */
    private List<Bonus> generateBonuses(int count) {
        List<Bonus> bonuses = new ArrayList<>();
        BonusType[] types = BonusType.values();

        for (int i = 0; i < count; i++) {
            BonusType type = types[i % types.length];
            bonuses.add(new Bonus(i + 1, type));
        }

        return bonuses;
    }

    /**
     * Count the number of fixed tiles on a board of given dimensions.
     */
    private int countFixedTiles(int rows, int cols) {
        int count = 0;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (isFixedTilePosition(row, col)) {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * Helper class to represent a position on the board.
     */
    private record Position(int row, int col) {}
}
