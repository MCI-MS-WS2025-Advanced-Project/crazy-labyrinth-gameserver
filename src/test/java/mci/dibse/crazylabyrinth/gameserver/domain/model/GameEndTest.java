package mci.dibse.crazylabyrinth.gameserver.domain.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import mci.dibse.crazylabyrinth.gameserver.domain.event.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.*;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Test Cases:
 * UT-GAMEEND-02: Game ends when player collects all treasures and returns to start
 *
 * Requirements: S4.7, S8
 */
@DisplayName("Game End Tests")
class GameEndTest {

    private Game game;
    private PathFindingService pathFindingService;
    private Player player1;
    private Player player2;

    @BeforeEach
    void setUp() {
        pathFindingService = new PathFindingService();
    }

    @Nested
    @DisplayName("UT-GAMEEND-02: Game End by Treasure Collection")
    class TreasureWinConditionTests {

        /**
         * UT-GAMEEND-02: Spielende bei Schatz-Zielbedingung
         * Verifies game ends when player collects all treasures and returns to start position
         */
        @Test
        @DisplayName("Game ends when player collects all treasures and returns home")
        void testGameEndsOnTreasureCompletion() {
            // GIVEN: Player with no treasures already at home
            // This simulates a player who already collected all treasures
            Board board = createSimpleBoard();
            player1 = new Player("p1", "Player1", PlayerColor.RED, new Coordinates(0, 0), List.of());
            player2 = new Player("p2", "Player2", PlayerColor.BLUE, new Coordinates(6, 6), List.of(new Treasure(1, "T1")));

            game = new Game(board, new ArrayList<>(List.of(player1, player2)), pathFindingService);
            game.start();

            // Player1 is at home with no treasures - should win on next move back home
            // First we need to ensure player1 is current player
            int attempts = 0;
            while (!game.getCurrentPlayer().equals(player1) && attempts < 10) {
                Player current = game.getCurrentPlayer();
                game.executePush(current.getId(), 1, Direction.RIGHT, List.of(Direction.UP, Direction.DOWN, Direction.RIGHT));
                game.executeMove(current.getId(), current.getCurrentPosition());
                attempts++;
            }

            game.clearDomainEvents();

            // WHEN: Player at home with all treasures collected makes a move back home
            game.executePush(player1.getId(), 1, Direction.RIGHT, List.of(Direction.UP, Direction.DOWN, Direction.RIGHT));
            game.executeMove(player1.getId(), new Coordinates(0, 0));

            // THEN: Player should have won
            assertTrue(player1.hasWon(), "Player should have won");

            // THEN: Winner should be set
            assertEquals(player1, game.getWinner(), "Winner should be player1");

            // THEN: GameFinishedEvent should be published
            List<DomainEvent> events = game.getDomainEvents();
            boolean hasFinishedEvent = events.stream()
                    .anyMatch(e -> e instanceof GameFinishedEvent);
            assertTrue(hasFinishedEvent, "GameFinishedEvent should be published");
        }

        /**
         * UT-GAMEEND-02: Spielende bei Schatz-Zielbedingung
         * Verifies game continues if player has not collected all treasures
         */
        @Test
        @DisplayName("Game does not end if player has not collected all treasures")
        void testGameContinuesWithoutAllTreasures() {
            // GIVEN: Player at home but still has treasures to collect
            Board board = createSimpleBoard();
            List<Treasure> treasures = List.of(
                    new Treasure(1, "Treasure1"),
                    new Treasure(2, "Treasure2"),
                    new Treasure(3, "Treasure3"));

            player1 = new Player("p1", "Player1", PlayerColor.RED, new Coordinates(0, 0), treasures);
            player2 = new Player("p2", "Player2", PlayerColor.BLUE, new Coordinates(6, 6), treasures);

            game = new Game(board, new ArrayList<>(List.of(player1, player2)), pathFindingService);
            game.start();

            // Ensure player1 is current
            int attempts2 = 0;
            while (!game.getCurrentPlayer().equals(player1) && attempts2 < 10) {
                Player current = game.getCurrentPlayer();
                game.executePush(current.getId(), 1, Direction.RIGHT, List.of(Direction.UP, Direction.DOWN, Direction.RIGHT));
                game.executeMove(current.getId(), current.getCurrentPosition());
                attempts2++;
            }

            // WHEN: Player at home but with uncollected treasures makes a move
            game.executePush(player1.getId(), 1, Direction.RIGHT, List.of(Direction.UP, Direction.DOWN, Direction.RIGHT));
            game.executeMove(player1.getId(), new Coordinates(0, 0));

            // THEN: Game should continue (player needs to collect treasures first)
            assertEquals(GameStatus.IN_PROGRESS, game.getStatus());
            assertNull(game.getWinner());
            assertFalse(player1.hasWon());
        }

        /**
         * UT-GAMEEND-02: Spielende bei Schatz-Zielbedingung
         * Verifies game continues if player collected treasures but not at start position
         */
        @Test
        @DisplayName("Game does not end if player has treasures but not at start")
        void testGameContinuesWhenNotAtHome() {
            // GIVEN: Player with empty treasure deck (already collected) but not at home
            Board board = createSimpleBoard();
            player1 = new Player("p1", "Player1", PlayerColor.RED, new Coordinates(0, 0), List.of());
            player2 = new Player("p2", "Player2", PlayerColor.BLUE, new Coordinates(6, 6), List.of(new Treasure(1, "T1")));

            game = new Game(board, new ArrayList<>(List.of(player1, player2)), pathFindingService);
            game.start();

            // Ensure player1 is current and in WAITING_FOR_PUSH state
            int attempts3 = 0;
            while ((!game.getCurrentPlayer().equals(player1) || game.getTurnState() != TurnState.WAITING_FOR_PUSH) && attempts3 < 10) {
                Player current = game.getCurrentPlayer();
                if (game.getTurnState() == TurnState.WAITING_FOR_PUSH) {
                    game.executePush(current.getId(), 1, Direction.RIGHT, List.of(Direction.UP, Direction.DOWN, Direction.RIGHT));
                }
                if (game.getTurnState() == TurnState.WAITING_FOR_MOVE) {
                    game.executeMove(current.getId(), current.getCurrentPosition());
                }
                attempts3++;
            }
            if (attempts3 >= 10) {
                throw new IllegalStateException("Could not make player1 current with WAITING_FOR_PUSH state after 10 attempts");
            }

            // WHEN: Player moves away from home (even with no treasures to collect)
            game.executePush(player1.getId(), 1, Direction.RIGHT, List.of(Direction.UP, Direction.DOWN, Direction.RIGHT));
            game.executeMove(player1.getId(), new Coordinates(0, 1));

            // THEN: Game should continue (player has no treasures but not at home either)
            assertEquals(GameStatus.IN_PROGRESS, game.getStatus());
            assertNull(game.getWinner(), "No winner should be set yet");
            // Note: hasWon() returns true ONLY if all treasures collected AND at home
            assertFalse(player1.hasWon(), "Player not at home so hasn't won");
        }
    }

    @Nested
    @DisplayName("Game State After End")
    class GameStateAfterEndTests {

        /**
         * UT-GAMEEND-02: Spielende bei Schatz-Zielbedingung
         * Verifies winner is correctly set after game ends
         */
        @Test
        @DisplayName("Winner is set after player wins")
        void testWinnerSetAfterGameEnd() {
            // GIVEN: Player with empty treasure deck at home position
            Board board = createSimpleBoard();
            player1 = new Player("p1", "Player1", PlayerColor.RED, new Coordinates(0, 0), List.of());
            player2 = new Player("p2", "Player2", PlayerColor.BLUE, new Coordinates(6, 6), List.of(new Treasure(1, "T1")));

            game = new Game(board, new ArrayList<>(List.of(player1, player2)), pathFindingService);
            game.start();

            // Ensure player1 is current
            int attempts4 = 0;
            while (!game.getCurrentPlayer().equals(player1) && attempts4 < 10) {
                Player current = game.getCurrentPlayer();
                game.executePush(current.getId(), 1, Direction.RIGHT, List.of(Direction.UP, Direction.DOWN, Direction.RIGHT));
                game.executeMove(current.getId(), current.getCurrentPosition());
                attempts4++;
            }

            game.clearDomainEvents();

            // WHEN: Player at home with no treasures makes a move (instant win)
            game.executePush(player1.getId(), 1, Direction.RIGHT, List.of(Direction.UP, Direction.DOWN, Direction.RIGHT));
            game.executeMove(player1.getId(), new Coordinates(0, 0));

            // THEN: Winner should be set
            assertEquals(player1, game.getWinner(), "Winner should be player1");
            assertTrue(player1.hasWon(), "Player should have won");
        }

        /**
         * UT-GAMEEND-02: Spielende bei Schatz-Zielbedingung
         * Verifies GameFinishedEvent contains correct winner information
         */
        @Test
        @DisplayName("GameFinishedEvent contains winner information")
        void testGameFinishedEventContainsWinner() {
            // GIVEN: Player with empty treasure deck at home position
            Board board = createSimpleBoard();
            player1 = new Player("p1", "Player1", PlayerColor.RED, new Coordinates(0, 0), List.of());
            player2 = new Player("p2", "Player2", PlayerColor.BLUE, new Coordinates(6, 6), List.of(new Treasure(1, "T1")));

            game = new Game(board, new ArrayList<>(List.of(player1, player2)), pathFindingService);
            game.start();

            // Ensure player1 is current
            int attempts5 = 0;
            while (!game.getCurrentPlayer().equals(player1) && attempts5 < 10) {
                Player current = game.getCurrentPlayer();
                game.executePush(current.getId(), 1, Direction.RIGHT, List.of(Direction.UP, Direction.DOWN, Direction.RIGHT));
                game.executeMove(current.getId(), current.getCurrentPosition());
                attempts5++;
            }

            game.clearDomainEvents();

            // WHEN: Player wins by moving home
            game.executePush(player1.getId(), 1, Direction.RIGHT, List.of(Direction.UP, Direction.DOWN, Direction.RIGHT));
            game.executeMove(player1.getId(), new Coordinates(0, 0));

            // THEN: GameFinishedEvent should contain winner ID
            List<DomainEvent> events = game.getDomainEvents();
            Optional<GameFinishedEvent> finishedEvent = events.stream()
                    .filter(e -> e instanceof GameFinishedEvent)
                    .map(e -> (GameFinishedEvent) e)
                    .findFirst();

            assertTrue(finishedEvent.isPresent(), "GameFinishedEvent should be present");
            assertEquals(player1.getId(), finishedEvent.get().getWinnerId());
        }
    }

    // ========== Helper Methods ==========

    private Board createSimpleBoard() {
        Tile[][] tiles = new Tile[7][7];
        for (int r = 0; r < 7; r++) {
            for (int c = 0; c < 7; c++) {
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
}
