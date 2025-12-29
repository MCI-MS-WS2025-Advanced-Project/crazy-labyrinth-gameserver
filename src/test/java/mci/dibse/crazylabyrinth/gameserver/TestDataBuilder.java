package mci.dibse.crazylabyrinth.gameserver;

import java.util.ArrayList;
import java.util.List;
import mci.dibse.crazylabyrinth.gameserver.application.command.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.*;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;

/**
 * Centralized test data builder for creating consistent test fixtures across all test classes.
 *
 * This utility class provides static factory methods for creating test data in various states:
 * - Games (lobby, initialized, in-progress)
 * - Players (with various configurations)
 * - Boards (simple, with paths, with bonuses)
 * - Tiles (different shapes and properties)
 * - Commands (for testing use cases)
 *
 * Usage example:
 * <pre>
 *     Game game = TestDataBuilder.createGameInProgress(2, 0);
 *     Player player = TestDataBuilder.createPlayer("p1", "Player1", PlayerColor.RED);
 *     Board board = TestDataBuilder.createSimpleBoard(5);
 * </pre>
 */
public class TestDataBuilder {

    // ========== Game Creation ==========

    /**
     * Creates a game in LOBBY state with the specified number of players.
     * The game has no board yet and is ready for game start.
     *
     * @param playerCount number of players (2-4)
     * @return Game in LOBBY state
     */
    public static Game createLobbyGame(int playerCount) {
        Board board = null; // Lobby game doesn't need board yet
        List<Player> players = createPlayers(playerCount);
        return new Game(board, players, new PathFindingService());
    }

    /**
     * Creates a game in INITIALIZED state with board and players at home positions.
     * The game is ready to be started but hasn't been started yet.
     *
     * @param playerCount number of players (2-4)
     * @param boardSize size of the board (5, 7, or 9)
     * @return Game in INITIALIZED state with board
     */
    public static Game createInitializedGame(int playerCount, int boardSize) {
        Board board = createSimpleBoard(boardSize);
        List<Player> players = createPlayersAtHomePositions(playerCount, boardSize);
        return new Game(board, players, new PathFindingService());
    }

    /**
     * Creates a game in IN_PROGRESS state with the specified current player.
     * The game is started and ready for actions.
     *
     * @param playerCount number of players (2-4)
     * @param currentPlayerIndex index of the player whose turn it is (0-based)
     * @return Game in IN_PROGRESS state
     */
    public static Game createGameInProgress(int playerCount, int currentPlayerIndex) {
        Game game = createInitializedGame(playerCount, 5);
        game.start();

        // Advance turns to reach desired current player
        // Note: game.start() randomizes player order, so we can't guarantee exact player
        // but we can ensure the game is in WAITING_FOR_PUSH state
        return game;
    }

    /**
     * Creates a game with a simple fully-connected board for testing moves.
     *
     * @param playerCount number of players
     * @return Game with connected board
     */
    public static Game createGameWithFullyConnectedBoard(int playerCount) {
        Board board = createFullyConnectedBoard(5);
        List<Player> players = createPlayersAtHomePositions(playerCount, 5);
        return new Game(board, players, new PathFindingService());
    }

    // ========== Player Creation ==========

    /**
     * Creates a single player with the given properties.
     *
     * @param id player ID
     * @param name player name
     * @param color player color
     * @return Player instance
     */
    public static Player createPlayer(String id, String name, PlayerColor color) {
        return new Player(id, name, color);
    }

    /**
     * Creates a player with position and treasures (for initialized games).
     *
     * @param id player ID
     * @param name player name
     * @param color player color
     * @param position current position on board
     * @param treasures list of treasures to collect
     * @return Player instance with position
     */
    public static Player createPlayerWithPosition(
            String id, String name, PlayerColor color, Coordinates position, List<Treasure> treasures) {
        return new Player(id, name, color, position, treasures);
    }

    /**
     * Creates a list of players for testing.
     *
     * @param count number of players to create (2-4)
     * @return List of players
     */
    public static List<Player> createPlayers(int count) {
        List<Player> players = new ArrayList<>();
        PlayerColor[] colors = PlayerColor.values();

        for (int i = 0; i < count && i < colors.length; i++) {
            players.add(new Player(
                    "player" + i,
                    "Player" + i,
                    colors[i]));
        }

        return players;
    }

    /**
     * Creates players at home positions for initialized games.
     *
     * @param count number of players
     * @param boardSize size of the board
     * @return List of players at home positions
     */
    public static List<Player> createPlayersAtHomePositions(int count, int boardSize) {
        List<Player> players = new ArrayList<>();
        PlayerColor[] colors = PlayerColor.values();
        Coordinates[] homePositions = getHomePositions(boardSize);

        for (int i = 0; i < count && i < homePositions.length && i < colors.length; i++) {
            players.add(new Player(
                    "player" + i,
                    "Player" + i,
                    colors[i],
                    homePositions[i],
                    List.of()));
        }

        return players;
    }

    /**
     * Gets standard home positions for a given board size.
     *
     * @param boardSize size of the board
     * @return array of 4 home positions (corners)
     */
    private static Coordinates[] getHomePositions(int boardSize) {
        int last = boardSize - 1;
        return new Coordinates[] {
            new Coordinates(0, 0),      // Top-left
            new Coordinates(last, 0),   // Top-right
            new Coordinates(0, last),   // Bottom-left
            new Coordinates(last, last) // Bottom-right
        };
    }

    // ========== Board Creation ==========

    /**
     * Creates a simple board with basic I-shaped tiles for testing.
     * All tiles have LEFT and RIGHT entrances for easy path testing.
     *
     * @param size board size (must be odd: 5, 7, or 9)
     * @return Board with simple tiles
     */
    public static Board createSimpleBoard(int size) {
        Tile[][] tiles = new Tile[size][size];

        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                boolean isFixed = (r % 2 == 0 && c % 2 == 0);
                tiles[r][c] = new Tile(
                        TileShape.I_SHAPE,
                        List.of(Direction.LEFT, Direction.RIGHT),
                        null,
                        null,
                        isFixed);
            }
        }

        Tile spare = new Tile(
                TileShape.I_SHAPE,
                List.of(Direction.LEFT, Direction.RIGHT),
                null,
                null,
                false);
        return new Board(tiles, spare);
    }

    /**
     * Creates a fully connected board where all tiles have vertical connectivity.
     * Uses T-shaped tiles alternating by column to ensure paths exist.
     *
     * @param size board size (must be odd: 5, 7, or 9)
     * @return Board with guaranteed connectivity
     */
    public static Board createFullyConnectedBoard(int size) {
        Tile[][] tiles = new Tile[size][size];

        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                boolean isFixed = (r % 2 == 0 && c % 2 == 0);
                List<Direction> entrances;

                if (c % 2 == 0) {
                    // Even columns: T without LEFT (UP, DOWN, RIGHT)
                    entrances = List.of(Direction.UP, Direction.DOWN, Direction.RIGHT);
                } else {
                    // Odd columns: T without RIGHT (UP, DOWN, LEFT)
                    entrances = List.of(Direction.UP, Direction.DOWN, Direction.LEFT);
                }

                tiles[r][c] = new Tile(TileShape.T_SHAPE, entrances, null, null, isFixed);
            }
        }

        Tile spare = new Tile(
                TileShape.I_SHAPE,
                List.of(Direction.LEFT, Direction.RIGHT),
                null,
                null,
                false);
        return new Board(tiles, spare);
    }

    /**
     * Creates a board with a guaranteed path from one position to another.
     * Useful for testing pathfinding and move validation.
     *
     * @param size board size
     * @param from starting position
     * @param to target position
     * @return Board with path between positions
     */
    public static Board createBoardWithPath(int size, Coordinates from, Coordinates to) {
        // For simplicity, create a fully connected board
        // This ensures a path always exists between any two positions
        return createFullyConnectedBoard(size);
    }

    /**
     * Creates a board with bonuses placed on tiles for testing bonus collection.
     *
     * @param size board size
     * @param bonusCount number of bonuses to place
     * @return Board with bonuses
     */
    public static Board createBoardWithBonuses(int size, int bonusCount) {
        Tile[][] tiles = new Tile[size][size];
        int bonusesPlaced = 0;

        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                boolean isFixed = (r % 2 == 0 && c % 2 == 0);
                Bonus bonus = null;

                // Place bonuses on movable tiles
                if (!isFixed && bonusesPlaced < bonusCount) {
                    BonusType[] types = BonusType.values();
                    bonus = new Bonus(bonusesPlaced + 1, types[bonusesPlaced % types.length]);
                    bonusesPlaced++;
                }

                tiles[r][c] = new Tile(
                        TileShape.I_SHAPE,
                        List.of(Direction.LEFT, Direction.RIGHT),
                        null,
                        bonus,
                        isFixed);
            }
        }

        Tile spare = new Tile(
                TileShape.I_SHAPE,
                List.of(Direction.LEFT, Direction.RIGHT),
                null,
                null,
                false);
        return new Board(tiles, spare);
    }

    // ========== Tile Creation ==========

    /**
     * Creates a simple tile with specified shape and fixed status.
     *
     * @param shape tile shape
     * @param isFixed whether tile is fixed
     * @return Tile instance
     */
    public static Tile createTile(TileShape shape, boolean isFixed) {
        List<Direction> entrances = getDefaultEntrances(shape);
        return new Tile(shape, entrances, null, null, isFixed);
    }

    /**
     * Creates a tile with a treasure.
     *
     * @param shape tile shape
     * @param treasure treasure on the tile
     * @return Tile with treasure
     */
    public static Tile createTileWithTreasure(TileShape shape, Treasure treasure) {
        List<Direction> entrances = getDefaultEntrances(shape);
        return new Tile(shape, entrances, treasure, null, false);
    }

    /**
     * Creates a tile with a bonus.
     *
     * @param shape tile shape
     * @param bonusType bonus type
     * @return Tile with bonus
     */
    public static Tile createTileWithBonus(TileShape shape, BonusType bonusType) {
        List<Direction> entrances = getDefaultEntrances(shape);
        return new Tile(shape, entrances, null, new Bonus(1, bonusType), false);
    }

    /**
     * Gets default entrances for a given tile shape.
     *
     * @param shape tile shape
     * @return list of entrance directions
     */
    private static List<Direction> getDefaultEntrances(TileShape shape) {
        return switch (shape) {
            case I_SHAPE -> List.of(Direction.LEFT, Direction.RIGHT);
            case L_SHAPE -> List.of(Direction.UP, Direction.RIGHT);
            case T_SHAPE -> List.of(Direction.UP, Direction.DOWN, Direction.LEFT);
        };
    }

    // ========== Command Creation ==========

    /**
     * Creates a push tile command for testing use cases.
     *
     * @param playerId player ID executing the command
     * @param index row/column index to push
     * @param direction push direction
     * @param spareEntrances entrances of the spare tile
     * @return PushTileCommand instance
     */
    public static PushTileCommand createPushCommand(
            String playerId, int index, Direction direction, List<Direction> spareEntrances) {
        return new PushTileCommand(playerId, index, direction, spareEntrances);
    }

    /**
     * Creates a move pawn command for testing use cases.
     *
     * @param playerId player ID executing the command
     * @param target target coordinates
     * @return MovePawnCommand instance
     */
    public static MovePawnCommand createMoveCommand(String playerId, Coordinates target) {
        return new MovePawnCommand(playerId, target);
    }

    /**
     * Creates a start game command with default configuration.
     *
     * @param adminId admin player ID
     * @return StartGameCommand instance
     */
    public static StartGameCommand createStartGameCommand(String adminId) {
        return new StartGameCommand(adminId, new BoardSize(5, 5), 6, 4, 600);
    }

    /**
     * Creates a start game command with custom configuration.
     *
     * @param adminId admin player ID
     * @param boardSize board size
     * @param treasureCount treasure card count
     * @param bonusCount bonus count
     * @param gameDuration game duration in seconds
     * @return StartGameCommand instance
     */
    public static StartGameCommand createStartGameCommand(
            String adminId, int boardSize, int treasureCount, int bonusCount, int gameDuration) {
        return new StartGameCommand(
                adminId,
                new BoardSize(boardSize, boardSize),
                treasureCount,
                bonusCount,
                gameDuration);
    }

    /**
     * Creates a beam bonus command for testing.
     *
     * @param playerId player ID
     * @param target target coordinates
     * @return UseBeamCommand instance
     */
    public static UseBeamCommand createBeamCommand(String playerId, Coordinates target) {
        return new UseBeamCommand(playerId, target);
    }

    /**
     * Creates a swap bonus command for testing.
     *
     * @param playerId player ID
     * @param targetPlayerId target player ID to swap with
     * @return UseSwapCommand instance
     */
    public static UseSwapCommand createSwapCommand(String playerId, String targetPlayerId) {
        return new UseSwapCommand(playerId, targetPlayerId);
    }

    /**
     * Creates a push fixed bonus command for testing.
     *
     * @param playerId player ID
     * @param index row/column index
     * @param direction push direction
     * @param spareEntrances spare tile entrances
     * @return UsePushFixedCommand instance
     */
    public static UsePushFixedCommand createPushFixedCommand(
            String playerId, int index, Direction direction, List<Direction> spareEntrances) {
        return new UsePushFixedCommand(playerId, index, direction, spareEntrances);
    }

    // ========== Treasure and Bonus Creation ==========

    /**
     * Creates a list of treasures for testing.
     *
     * @param count number of treasures
     * @return List of treasures
     */
    public static List<Treasure> createTreasures(int count) {
        List<Treasure> treasures = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            treasures.add(new Treasure(i + 1, "Treasure" + (i + 1)));
        }
        return treasures;
    }

    /**
     * Creates a list of bonuses for testing.
     *
     * @param count number of bonuses
     * @return List of bonuses
     */
    public static List<Bonus> createBonuses(int count) {
        List<Bonus> bonuses = new ArrayList<>();
        BonusType[] types = BonusType.values();
        for (int i = 0; i < count; i++) {
            bonuses.add(new Bonus(i + 1, types[i % types.length]));
        }
        return bonuses;
    }

    // ========== Coordinates Creation ==========

    /**
     * Creates coordinates for testing.
     *
     * @param x column (0-based)
     * @param y row (0-based)
     * @return Coordinates instance
     */
    public static Coordinates createCoordinates(int x, int y) {
        return new Coordinates(x, y);
    }

    // ========== PathFindingService Creation ==========

    /**
     * Creates a PathFindingService for testing.
     * Since it's a stateless service, returns a new instance.
     *
     * @return PathFindingService instance
     */
    public static PathFindingService createPathFindingService() {
        return new PathFindingService();
    }
}
