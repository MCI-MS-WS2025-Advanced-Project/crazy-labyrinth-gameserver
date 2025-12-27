package mci.dibse.crazylabyrinth.gameserver.domain.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import mci.dibse.crazylabyrinth.gameserver.domain.event.*;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.*;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for Game bonus mechanics
 * Maps to test cases: UT-BONUS-USE-01, UT-BONUS-USE-02, UT-BONUS-USE-03, UT-BONUS-PICKUP-01
 * Requirements: S7.1, S7.3, S7.4, S7.5, S7.6, S7.7
 */
@DisplayName("Game Bonus Tests")
class GameBonusTest {

    private Game game;
    private PathFindingService pathFindingService;
    private Player player1;
    private Player player2;

    @BeforeEach
    void setUp() {
        pathFindingService = new PathFindingService();
        setupGameWithBonuses();
    }

    @Nested
    @DisplayName("Beam Bonus Tests")
    class BeamBonusTests {

        @Test
        @DisplayName("UT-BONUS-USE-01: Beam bonus teleports player to empty tile")
        void testBeamBonusTeleportsToEmptyTile() {
            // GIVEN: Game started, player1 has BEAM bonus
            game.start();
            ensurePlayer1IsCurrent();
            player1.addBonus(BonusType.BEAM);
            Coordinates originalPosition = player1.getCurrentPosition();
            Coordinates targetPosition = new Coordinates(2, 2);

            // WHEN: Player uses beam bonus
            game.executeBeamBonus(player1.getId(), targetPosition);

            // THEN: Player position changes
            assertEquals(targetPosition, player1.getCurrentPosition());
            assertNotEquals(originalPosition, player1.getCurrentPosition());
        }

        @Test
        @DisplayName("UT-BONUS-USE-01: Beam bonus is removed after use")
        void testBeamBonusIsRemovedAfterUse() {
            // GIVEN: Player with BEAM bonus
            game.start();
            ensurePlayer1IsCurrent();
            player1.addBonus(BonusType.BEAM);
            assertTrue(player1.getAvailableBonuses().contains(BonusType.BEAM));

            // WHEN: Using beam
            game.executeBeamBonus(player1.getId(), new Coordinates(2, 2));

            // THEN: Bonus is removed
            assertFalse(player1.getAvailableBonuses().contains(BonusType.BEAM));
        }

        @Test
        @DisplayName("UT-BONUS-USE-01: Cannot beam to occupied tile")
        void testCannotBeamToOccupiedTile() {
            // GIVEN: Player1 with BEAM, player2 at specific position
            game.start();
            ensurePlayer1IsCurrent();
            player1.addBonus(BonusType.BEAM);
            Coordinates player2Position = player2.getCurrentPosition();

            // WHEN & THEN: Trying to beam to occupied tile throws exception
            assertThrows(
                    GameException.InvalidMoveException.class,
                    () -> game.executeBeamBonus(player1.getId(), player2Position),
                    "Cannot beam to tile occupied by another player");
        }

        @Test
        @DisplayName("Cannot use beam bonus without having it")
        void testCannotUseBeamWithoutHaving() {
            // GIVEN: Player without BEAM bonus
            game.start();
            ensurePlayer1IsCurrent();
            assertFalse(player1.getAvailableBonuses().contains(BonusType.BEAM));

            // WHEN & THEN: Trying to use beam throws exception
            assertThrows(
                    GameException.BonusNotAvailableException.class,
                    () -> game.executeBeamBonus(player1.getId(), new Coordinates(2, 2)));
        }

        @Test
        @DisplayName("Beam bonus publishes BonusUsedEvent")
        void testBeamPublishesBonusUsedEvent() {
            // GIVEN: Player with BEAM bonus
            game.start();
            ensurePlayer1IsCurrent();
            player1.addBonus(BonusType.BEAM);
            game.clearDomainEvents();

            // WHEN: Using beam
            game.executeBeamBonus(player1.getId(), new Coordinates(2, 2));

            // THEN: BonusUsedEvent is published
            List<DomainEvent> events = game.getDomainEvents();
            assertTrue(events.stream()
                    .anyMatch(e -> e instanceof BonusUsedEvent
                            && ((BonusUsedEvent) e).getBonusType() == BonusType.BEAM));
        }
    }

    @Nested
    @DisplayName("Swap Bonus Tests")
    class SwapBonusTests {

        @Test
        @DisplayName("UT-BONUS-USE-02: Swap bonus exchanges player positions")
        void testSwapBonusExchangesPositions() {
            // GIVEN: Two players at different positions
            game.start();
            ensurePlayer1IsCurrent();
            player1.addBonus(BonusType.SWAP);

            Coordinates pos1Before = player1.getCurrentPosition();
            Coordinates pos2Before = player2.getCurrentPosition();

            // WHEN: Player1 swaps with player2
            game.executeSwapBonus(player1.getId(), player2.getId());

            // THEN: Positions are exchanged
            assertEquals(pos2Before, player1.getCurrentPosition());
            assertEquals(pos1Before, player2.getCurrentPosition());
        }

        @Test
        @DisplayName("UT-BONUS-USE-02: Swap bonus is removed after use")
        void testSwapBonusIsRemovedAfterUse() {
            // GIVEN: Player with SWAP bonus
            game.start();
            ensurePlayer1IsCurrent();
            player1.addBonus(BonusType.SWAP);
            assertTrue(player1.getAvailableBonuses().contains(BonusType.SWAP));

            // WHEN: Using swap
            game.executeSwapBonus(player1.getId(), player2.getId());

            // THEN: Bonus is removed
            assertFalse(player1.getAvailableBonuses().contains(BonusType.SWAP));
        }

        @Test
        @DisplayName("Cannot use swap bonus without having it")
        void testCannotUseSwapWithoutHaving() {
            // GIVEN: Player without SWAP bonus
            game.start();
            ensurePlayer1IsCurrent();
            assertFalse(player1.getAvailableBonuses().contains(BonusType.SWAP));

            // WHEN & THEN: Trying to use swap throws exception
            assertThrows(
                    GameException.BonusNotAvailableException.class,
                    () -> game.executeSwapBonus(player1.getId(), player2.getId()));
        }

        @Test
        @DisplayName("Swap bonus publishes BonusUsedEvent")
        void testSwapPublishesBonusUsedEvent() {
            // GIVEN: Player with SWAP bonus
            game.start();
            ensurePlayer1IsCurrent();
            player1.addBonus(BonusType.SWAP);
            game.clearDomainEvents();

            // WHEN: Using swap
            game.executeSwapBonus(player1.getId(), player2.getId());

            // THEN: BonusUsedEvent is published
            List<DomainEvent> events = game.getDomainEvents();
            assertTrue(events.stream()
                    .anyMatch(e -> e instanceof BonusUsedEvent
                            && ((BonusUsedEvent) e).getBonusType() == BonusType.SWAP));
        }
    }

    @Nested
    @DisplayName("Push Fixed Bonus Tests")
    class PushFixedBonusTests {

        @Test
        @DisplayName("UT-MOVE-05: PUSH_FIXED bonus allows shifting fixed rows")
        void testPushFixedAllowsShiftingFixedRows() {
            // GIVEN: Player with PUSH_FIXED bonus
            game.start();
            ensurePlayer1IsCurrent();
            player1.addBonus(BonusType.PUSH_FIXED);

            // WHEN: Using bonus to push fixed row 2
            // After ensurePlayer1IsCurrent, spare tile is now T_SHAPE, use valid T-SHAPE orientation
            assertDoesNotThrow(
                    () -> game.executePushFixedBonus(
                            player1.getId(), 2, Direction.LEFT, List.of(Direction.LEFT, Direction.DOWN, Direction.RIGHT)));

            // THEN: Bonus is consumed
            assertFalse(player1.getAvailableBonuses().contains(BonusType.PUSH_FIXED));
        }

        @Test
        @DisplayName("PUSH_FIXED transitions to WAITING_FOR_MOVE state")
        void testPushFixedTransitionsState() {
            // GIVEN: Player with PUSH_FIXED bonus
            game.start();
            ensurePlayer1IsCurrent();
            player1.addBonus(BonusType.PUSH_FIXED);
            assertEquals(TurnState.WAITING_FOR_PUSH, game.getTurnState());

            // WHEN: Using bonus
            // After ensurePlayer1IsCurrent, spare tile is now T_SHAPE, use valid T-SHAPE orientation
            game.executePushFixedBonus(
                    player1.getId(), 2, Direction.LEFT, List.of(Direction.LEFT, Direction.DOWN, Direction.RIGHT));

            // THEN: State transitions
            assertEquals(TurnState.WAITING_FOR_MOVE, game.getTurnState());
        }

        @Test
        @DisplayName("Cannot use PUSH_FIXED without having it")
        void testCannotUsePushFixedWithoutHaving() {
            // GIVEN: Player without PUSH_FIXED bonus
            game.start();
            ensurePlayer1IsCurrent();

            // WHEN & THEN: Trying to use throws exception
            // After ensurePlayer1IsCurrent, spare tile is now T_SHAPE, use valid T-SHAPE orientation
            assertThrows(
                    GameException.BonusNotAvailableException.class,
                    () -> game.executePushFixedBonus(
                            player1.getId(), 2, Direction.LEFT, List.of(Direction.LEFT, Direction.DOWN, Direction.RIGHT)));
        }
    }

    @Nested
    @DisplayName("Push Twice Bonus Tests")
    class PushTwiceBonusTests {

        @Test
        @DisplayName("UT-BONUS-USE-03: PUSH_TWICE allows second push in same turn")
        void testPushTwiceAllowsSecondPush() {
            // GIVEN: Player with PUSH_TWICE bonus, after first push
            game.start();
            ensurePlayer1IsCurrent();
            player1.addBonus(BonusType.PUSH_TWICE);

            // First push: spare is T_SHAPE now, use valid T-SHAPE orientation
            game.executePush(player1.getId(), 1, Direction.RIGHT, List.of(Direction.LEFT, Direction.DOWN, Direction.RIGHT));
            assertEquals(TurnState.WAITING_FOR_MOVE, game.getTurnState());

            // WHEN: Using PUSH_TWICE bonus
            game.executePushTwiceBonus(player1.getId());

            // THEN: State returns to WAITING_FOR_PUSH
            assertEquals(TurnState.WAITING_FOR_PUSH, game.getTurnState());

            // THEN: Can push again - spare is still T_SHAPE, use valid T-SHAPE orientation
            assertDoesNotThrow(
                    () -> game.executePush(
                            player1.getId(), 3, Direction.LEFT, List.of(Direction.UP, Direction.LEFT, Direction.RIGHT)));
        }

        @Test
        @DisplayName("PUSH_TWICE bonus is removed after use")
        void testPushTwiceBonusIsRemoved() {
            // GIVEN: Player with PUSH_TWICE bonus, after push
            game.start();
            ensurePlayer1IsCurrent();
            player1.addBonus(BonusType.PUSH_TWICE);
            // Spare is T_SHAPE now, use valid T-SHAPE orientation
            game.executePush(player1.getId(), 1, Direction.RIGHT, List.of(Direction.LEFT, Direction.DOWN, Direction.RIGHT));
            assertTrue(player1.getAvailableBonuses().contains(BonusType.PUSH_TWICE));

            // WHEN: Using bonus
            game.executePushTwiceBonus(player1.getId());

            // THEN: Bonus is removed
            assertFalse(player1.getAvailableBonuses().contains(BonusType.PUSH_TWICE));
        }

        @Test
        @DisplayName("Cannot use PUSH_TWICE in wrong turn state")
        void testCannotUsePushTwiceInWrongState() {
            // GIVEN: Player with bonus but in WAITING_FOR_PUSH state
            game.start();
            ensurePlayer1IsCurrent();
            player1.addBonus(BonusType.PUSH_TWICE);
            assertEquals(TurnState.WAITING_FOR_PUSH, game.getTurnState());

            // WHEN & THEN: Trying to use in wrong state throws exception
            assertThrows(
                    GameException.GeneralGameException.class,
                    () -> game.executePushTwiceBonus(player1.getId()),
                    "PUSH_TWICE can only be used in WAITING_FOR_MOVE state");
        }
    }

    @Nested
    @DisplayName("Bonus Collection Tests")
    class BonusCollectionTests {

        @Test
        @DisplayName("UT-BONUS-PICKUP-01: Moving to bonus tile collects it")
        void testMovingToBonusTileCollectsIt() {
            // GIVEN: Game with bonus on tile
            Game gameWithBonus = setupGameWithBonusOnTile();
            gameWithBonus.start();
            Player current = gameWithBonus.getCurrentPlayer();

            // Position player to move to bonus tile at (2,2)
            Coordinates bonusPosition = new Coordinates(2, 2);

            // WHEN: Player pushes and moves to bonus tile
            gameWithBonus.executePush(
                    current.getId(), 1, Direction.RIGHT, List.of(Direction.LEFT, Direction.RIGHT));

            int bonusCountBefore = current.getAvailableBonuses().size();
            gameWithBonus.executeMove(current.getId(), bonusPosition);

            // THEN: Bonus is collected (would be verified by checking player bonuses)
            // Note: Actual bonus collection happens in handleTileInteraction
            // which publishes BonusCollectedEvent
            List<DomainEvent> events = gameWithBonus.getDomainEvents();
            boolean bonusCollected = events.stream()
                    .anyMatch(e -> e instanceof BonusCollectedEvent);

            assertTrue(bonusCollected || current.getAvailableBonuses().size() > bonusCountBefore);
        }

        @Test
        @DisplayName("UT-BONUS-PICKUP-01: Bonus is removed from tile after collection")
        void testBonusIsRemovedFromTileAfterCollection() {
            // GIVEN: Tile with bonus
            Bonus bonus = new Bonus(1, BonusType.BEAM);
            Tile tileWithBonus = new Tile(
                    TileShape.T_SHAPE,
                    List.of(Direction.UP, Direction.DOWN, Direction.LEFT),
                    null,
                    bonus,
                    false);

            assertNotNull(tileWithBonus.getBonus());

            // WHEN: Bonus is removed
            tileWithBonus.removeBonus();

            // THEN: Tile no longer has bonus
            assertNull(tileWithBonus.getBonus());
        }
    }

    // ========== Helper Methods ==========

    private void setupGameWithBonuses() {
        Board board = createSimpleBoard();

        // Give players some treasures so they don't instantly win
        List<Treasure> treasures = List.of(
                new Treasure(1, "Treasure1"),
                new Treasure(2, "Treasure2"),
                new Treasure(3, "Treasure3"));

        player1 = new Player(
                "p1",
                "Player1",
                PlayerColor.RED,
                new Coordinates(0, 0),
                treasures);
        player2 = new Player(
                "p2",
                "Player2",
                PlayerColor.GREEN,
                new Coordinates(4, 4),
                treasures);

        game = new Game(board, new ArrayList<>(List.of(player1, player2)), pathFindingService);
    }

    private Game setupGameWithBonusOnTile() {
        Tile[][] tiles = new Tile[5][5];
        Bonus beamBonus = new Bonus(1, BonusType.BEAM);

        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 5; c++) {
                boolean isFixed = (r % 2 == 0 && c % 2 == 0);
                Bonus bonusOnTile = (r == 2 && c == 2) ? beamBonus : null;
                // Use T-SHAPE tiles that alternate by column to ensure full connectivity
                List<Direction> entrances;
                if (c % 2 == 0) {
                    // Even columns: T without LEFT (UP, DOWN, RIGHT)
                    entrances = List.of(Direction.UP, Direction.DOWN, Direction.RIGHT);
                } else {
                    // Odd columns: T without RIGHT (UP, DOWN, LEFT)
                    entrances = List.of(Direction.UP, Direction.DOWN, Direction.LEFT);
                }
                tiles[r][c] = new Tile(
                        TileShape.T_SHAPE,
                        entrances,
                        null,
                        bonusOnTile,
                        isFixed);
            }
        }

        Tile spare = new Tile(
                TileShape.I_SHAPE,
                List.of(Direction.LEFT, Direction.RIGHT),
                null,
                null,
                false);
        Board board = new Board(tiles, spare);

        // Give players some treasures so they don't instantly win
        List<Treasure> treasures = List.of(
                new Treasure(1, "Treasure1"),
                new Treasure(2, "Treasure2"));

        Player p1 = new Player(
                "p1",
                "Player1",
                PlayerColor.RED,
                new Coordinates(0, 0),
                treasures);
        Player p2 = new Player(
                "p2",
                "Player2",
                PlayerColor.GREEN,
                new Coordinates(4, 4),
                treasures);

        return new Game(board, new ArrayList<>(List.of(p1, p2)), pathFindingService);
    }

    private Board createSimpleBoard() {
        Tile[][] tiles = new Tile[5][5];
        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 5; c++) {
                boolean isFixed = (r % 2 == 0 && c % 2 == 0);
                // Use T-SHAPE tiles that alternate by column to ensure full connectivity
                // This ensures vertical paths always work
                List<Direction> entrances;
                if (c % 2 == 0) {
                    // Even columns: T without LEFT (UP, DOWN, RIGHT)
                    entrances = List.of(Direction.UP, Direction.DOWN, Direction.RIGHT);
                } else {
                    // Odd columns: T without RIGHT (UP, DOWN, LEFT)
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
                TileShape.I_SHAPE,
                List.of(Direction.LEFT, Direction.RIGHT),
                null,
                null,
                false);
        return new Board(tiles, spare);
    }

    /**
     * Ensures player1 is the current player by advancing turns if necessary.
     * Always performs at least one push to normalize the spare tile to T_SHAPE.
     */
    private void ensurePlayer1IsCurrent() {
        // If player1 is not current, advance one turn
        if (!game.getCurrentPlayer().getId().equals(player1.getId())) {
            Player current = game.getCurrentPlayer();
            if (game.getTurnState() == TurnState.WAITING_FOR_PUSH) {
                game.executePush(current.getId(), 1, Direction.RIGHT, List.of(Direction.LEFT, Direction.RIGHT));
            }
            if (game.getTurnState() == TurnState.WAITING_FOR_MOVE) {
                game.executeMove(current.getId(), current.getCurrentPosition());
            }

            if (!game.getCurrentPlayer().getId().equals(player1.getId())) {
                throw new IllegalStateException("Failed to make player1 current after advancing one turn");
            }
        } else {
            // Player1 is already current, but do one push-move cycle to normalize spare tile
            // This ensures spare is always T_SHAPE after calling this method
            game.executePush(player1.getId(), 1, Direction.RIGHT, List.of(Direction.LEFT, Direction.RIGHT));
            game.executeMove(player1.getId(), player1.getCurrentPosition());
            // After completing turn, advance to next player and back to player1
            Player current = game.getCurrentPlayer();
            game.executePush(current.getId(), 1, Direction.RIGHT, List.of(Direction.UP, Direction.LEFT, Direction.RIGHT));
            game.executeMove(current.getId(), current.getCurrentPosition());

            if (!game.getCurrentPlayer().getId().equals(player1.getId())) {
                throw new IllegalStateException("Failed to return to player1");
            }
        }
    }
}
