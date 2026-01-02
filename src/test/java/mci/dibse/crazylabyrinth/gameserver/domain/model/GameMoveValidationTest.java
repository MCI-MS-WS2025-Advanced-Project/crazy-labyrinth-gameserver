package mci.dibse.crazylabyrinth.gameserver.domain.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.*;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Test Cases:
 * UT-MOVE-04: Fixed paths not shiftable without bonus
 * UT-MOVE-07: Player can walk over other players
 *
 * Requirements: S4.4.4, S4.4.6
 */
@DisplayName("Game Move Validation Tests")
class GameMoveValidationTest {

    private Game game;
    private PathFindingService pathFindingService;
    private Player player1;
    private Player player2;
    private Player player3;

    @BeforeEach
    void setUp() {
        pathFindingService = new PathFindingService();
    }

    @Nested
    @DisplayName("UT-MOVE-04: Fixed Paths Not Shiftable Without Bonus")
    class FixedPathsTests {

        /**
         * UT-MOVE-04: Feste Gänge nicht schiebbar ohne Bonus
         * Verifies that fixed rows/columns cannot be shifted without bonus
         */
        @Test
        @DisplayName("Cannot shift fixed row/column without bonus")
        void testCannotShiftFixedWithoutBonus() {
            // GIVEN: Board initialized with fixed paths at even positions
            // Player has no bonus
            Board board = createBoardWithFixedTiles();
            player1 = new Player("p1", "Player1", PlayerColor.RED, new Coordinates(0, 0), List.of());
            player2 = new Player("p2", "Player2", PlayerColor.BLUE, new Coordinates(6, 6), List.of());
            game = new Game(board, new ArrayList<>(List.of(player1, player2)), pathFindingService);

            // WHEN: Game starts
            game.start();
            Player current = game.getCurrentPlayer();

            // THEN: Trying to push fixed row 2 (even index) throws exception
            assertThrows(
                    GameException.InvalidPushException.class,
                    () -> game.executePush(
                            current.getId(),
                            2,
                            Direction.LEFT,
                            List.of(Direction.LEFT, Direction.DOWN, Direction.RIGHT)),
                    "Should not be able to push fixed row without bonus");

            // THEN: Trying to push fixed column 4 (even index) throws exception
            assertThrows(
                    GameException.InvalidPushException.class,
                    () -> game.executePush(
                            current.getId(),
                            4,
                            Direction.UP,
                            List.of(Direction.UP, Direction.LEFT, Direction.RIGHT)),
                    "Should not be able to push fixed column without bonus");
        }

        /**
         * UT-MOVE-04: Feste Gänge nicht schiebbar ohne Bonus
         * Verifies that movable rows/columns can be shifted without bonus
         */
        @Test
        @DisplayName("Can shift movable row/column without bonus")
        void testCanShiftMovableWithoutBonus() {
            // GIVEN: Board initialized, player has no bonus
            Board board = createBoardWithFixedTiles();
            player1 = new Player("p1", "Player1", PlayerColor.RED, new Coordinates(0, 0), List.of());
            player2 = new Player("p2", "Player2", PlayerColor.BLUE, new Coordinates(6, 6), List.of());
            game = new Game(board, new ArrayList<>(List.of(player1, player2)), pathFindingService);

            game.start();
            Player current = game.getCurrentPlayer();

            // WHEN: Pushing movable row 1 (odd index)
            // THEN: Should succeed
            assertDoesNotThrow(
                    () -> game.executePush(
                            current.getId(),
                            1,
                            Direction.RIGHT,
                            List.of(Direction.UP, Direction.DOWN, Direction.RIGHT)));
        }
    }

    @Nested
    @DisplayName("UT-MOVE-07: Player Can Walk Over Other Players")
    class WalkOverPlayersTests {

        /**
         * UT-MOVE-07: Spieler darf über andere Spieler laufen
         * Verifies that a player can walk through tiles occupied by other players
         */
        @Test
        @DisplayName("Player can move through tiles occupied by other players")
        void testPlayerCanWalkThroughOtherPlayers() {
            // GIVEN: Two players on a straight path
            // Player A on (0,0), Player B on (3,0)
            // Continuous path from (0,0) to (6,0)
            Board board = createHorizontalCorridorBoard();

            player1 = new Player("p1", "PlayerA", PlayerColor.RED, new Coordinates(0, 0), List.of(new Treasure(1, "T1")));
            player2 = new Player("p2", "PlayerB", PlayerColor.BLUE, new Coordinates(3, 0), List.of(new Treasure(2, "T2")));

            game = new Game(board, new ArrayList<>(List.of(player1, player2)), pathFindingService);
            game.start();

            // Ensure Player A is current
            ensurePlayerIsCurrent(player1);

            // WHEN: Player A moves from (0,0) to (6,0), passing through B
            game.executePush(player1.getId(), 1, Direction.RIGHT, List.of(Direction.UP, Direction.DOWN, Direction.RIGHT));

            // THEN: Path should be valid and move should succeed
            assertDoesNotThrow(
                    () -> game.executeMove(player1.getId(), new Coordinates(6, 0)),
                    "Player should be able to move through other players");

            // Verify player A reached destination
            assertEquals(new Coordinates(6, 0), player1.getCurrentPosition());

            // Verify player B hasn't moved
            assertEquals(new Coordinates(3, 0), player2.getCurrentPosition());
        }

        /**
         * UT-MOVE-07: Spieler darf über andere Spieler laufen
         * Verifies that pathfinding algorithm allows walking over other players
         */
        @Test
        @DisplayName("Path finding considers walkable over other players")
        void testPathFindingAllowsWalkingOverPlayers() {
            // GIVEN: Board with players blocking path
            Board board = createHorizontalCorridorBoard();

            player1 = new Player("p1", "PlayerA", PlayerColor.RED, new Coordinates(0, 0), List.of(new Treasure(1, "T1")));
            player2 = new Player("p2", "PlayerB", PlayerColor.BLUE, new Coordinates(3, 0), List.of(new Treasure(2, "T2")));

            game = new Game(board, new ArrayList<>(List.of(player1, player2)), pathFindingService);
            game.start();

            ensurePlayerIsCurrent(player1);

            game.executePush(player1.getId(), 1, Direction.RIGHT, List.of(Direction.UP, Direction.DOWN, Direction.RIGHT));

            // WHEN: Checking if path exists through player B
            Coordinates start = player1.getCurrentPosition();
            Coordinates end = new Coordinates(6, 0);

            // THEN: Path should be found (PathFindingService allows walking over players)
            boolean pathExists = pathFindingService.isPathValid(board, start, end);
            assertTrue(pathExists, "Path should exist through other player");
        }

        /**
         * UT-MOVE-03: Kein Feld mit zwei Spielern
         * Verifies that a player cannot stop on a tile occupied by another player
         */
        @Test
        @DisplayName("Cannot stop on tile occupied by another player")
        void testCannotStopOnOccupiedTile() {
            // GIVEN: Two players on a path
            Board board = createHorizontalCorridorBoard();

            player1 = new Player("p1", "PlayerA", PlayerColor.RED, new Coordinates(0, 0), List.of(new Treasure(1, "T1")));
            player2 = new Player("p2", "PlayerB", PlayerColor.BLUE, new Coordinates(3, 0), List.of(new Treasure(2, "T2")));

            game = new Game(board, new ArrayList<>(List.of(player1, player2)), pathFindingService);
            game.start();

            ensurePlayerIsCurrent(player1);

            game.executePush(player1.getId(), 1, Direction.RIGHT, List.of(Direction.UP, Direction.DOWN, Direction.RIGHT));

            // WHEN: Player A tries to move to player B's position
            // THEN: Should throw exception (cannot stop on occupied tile)
            assertThrows(
                    GameException.InvalidMoveException.class,
                    () -> game.executeMove(player1.getId(), new Coordinates(3, 0)),
                    "Cannot stop on tile occupied by another player");
        }
    }

    // ========== Helper Methods ==========

    private Board createBoardWithFixedTiles() {
        Tile[][] tiles = new Tile[7][7];
        for (int r = 0; r < 7; r++) {
            for (int c = 0; c < 7; c++) {
                // Fixed tiles at even row AND even column positions
                boolean isFixed = (r % 2 == 0 && c % 2 == 0);
                List<Direction> entrances;
                if (c % 2 == 0) {
                    entrances = List.of(Direction.UP, Direction.DOWN, Direction.RIGHT);
                } else {
                    entrances = List.of(Direction.UP, Direction.DOWN, Direction.LEFT);
                }
                tiles[r][c] = new Tile(
                        TileShape.T_SHAPE,
                        entrances,
                        null,
                        null,
                        isFixed);
            }
        }

        Tile spare = new Tile(
                TileShape.T_SHAPE,
                List.of(Direction.UP, Direction.DOWN, Direction.RIGHT),
                null,
                null,
                false);
        return new Board(tiles, spare);
    }

    private Board createHorizontalCorridorBoard() {
        // Create 7x7 board with horizontal corridor in row 0
        Tile[][] tiles = new Tile[7][7];
        for (int r = 0; r < 7; r++) {
            for (int c = 0; c < 7; c++) {
                boolean isFixed = (r % 2 == 0 && c % 2 == 0);
                List<Direction> entrances;
                if (r == 0) {
                    // Row 0: horizontal corridor
                    entrances = List.of(Direction.LEFT, Direction.RIGHT);
                } else {
                    // Other rows: use alternating pattern for horizontal connectivity
                    if (c % 2 == 0) {
                        entrances = List.of(Direction.UP, Direction.DOWN, Direction.RIGHT);
                    } else {
                        entrances = List.of(Direction.UP, Direction.DOWN, Direction.LEFT);
                    }
                }
                tiles[r][c] = new Tile(
                        r == 0 ? TileShape.I_SHAPE : TileShape.T_SHAPE,
                        entrances,
                        null,
                        null,
                        isFixed);
            }
        }

        Tile spare = new Tile(
                TileShape.T_SHAPE,
                List.of(Direction.UP, Direction.DOWN, Direction.RIGHT),
                null,
                null,
                false);
        return new Board(tiles, spare);
    }

    private void ensurePlayerIsCurrent(Player targetPlayer) {
        int maxAttempts = 20; // Increased for 3-player games
        int attempts = 0;
        while (!game.getCurrentPlayer().getId().equals(targetPlayer.getId()) && attempts < maxAttempts) {
            Player current = game.getCurrentPlayer();
            if (game.getTurnState() == TurnState.WAITING_FOR_PUSH) {
                game.executePush(current.getId(), 1, Direction.RIGHT, List.of(Direction.UP, Direction.DOWN, Direction.RIGHT));
            }
            if (game.getTurnState() == TurnState.WAITING_FOR_MOVE) {
                game.executeMove(current.getId(), current.getCurrentPosition());
            }
            attempts++;
        }
        if (attempts >= maxAttempts) {
            throw new IllegalStateException("Could not make " + targetPlayer.getId() + " the current player after " + maxAttempts + " attempts");
        }
    }
}
