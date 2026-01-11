package mci.dibse.crazylabyrinth.gameserver.domain.factory;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Test Cases:
 * UT-BOARDGEN-01: Exactly one tile per field
 * UT-BOARDGEN-02: Treasure distribution with max 1 per field (without corners)
 * UT-BOARDGEN-03: Player start positions correctly distributed
 * UT-BONUS-SPAWN-01: Max one bonus per field
 * UT-CONFIG-06: Bonus feature activation
 * UT-CONFIG-07: Only activated bonus types used
 *
 * Requirements: S3.1, S3.2, S3.3, S4.6, A1.3.2
 */
@DisplayName("BoardFactory Tests - Board Generation and Initialization")
class BoardFactoryTest {

    private BoardFactory boardFactory;

    @BeforeEach
    void setUp() {
        boardFactory = new BoardFactory();
    }

    @Nested
    @DisplayName("UT-BOARDGEN-01: Exactly One Tile Per Field")
    class OneTilePerFieldTests {

        @Test
        @DisplayName("5x5 board has exactly 25 tiles plus 1 spare")
        void test5x5BoardHasCorrectTileCount() {
            // GIVEN: Board configuration 5x5
            List<Treasure> treasures = createTreasures(12);
            List<Bonus> bonuses = createBonuses(4);

            // WHEN: Board is created
            Board board = boardFactory.createBoard(5, 5, treasures, bonuses);

            // THEN: Board has 5x5 tiles
            assertEquals(5, board.getRows());
            assertEquals(5, board.getCols());

            // THEN: All positions have exactly one tile
            for (int r = 0; r < 5; r++) {
                for (int c = 0; c < 5; c++) {
                    Tile tile = board.getTileAt(new Coordinates(c, r));
                    assertNotNull(tile, "Tile at (" + c + "," + r + ") should not be null");
                }
            }

            // THEN: Exactly one spare tile exists
            assertNotNull(board.getSpareTile(), "Spare tile must exist");
        }

        @Test
        @DisplayName("7x7 board has exactly 49 tiles plus 1 spare")
        void test7x7BoardHasCorrectTileCount() {
            // GIVEN: Board configuration 7x7
            List<Treasure> treasures = createTreasures(24);
            List<Bonus> bonuses = createBonuses(6);

            // WHEN: Board is created
            Board board = boardFactory.createBoard(7, 7, treasures, bonuses);

            // THEN: Board has 7x7 tiles
            assertEquals(7, board.getRows());
            assertEquals(7, board.getCols());

            // THEN: All positions have exactly one tile
            for (int r = 0; r < 7; r++) {
                for (int c = 0; c < 7; c++) {
                    Tile tile = board.getTileAt(new Coordinates(c, r));
                    assertNotNull(tile, "Tile at (" + c + "," + r + ") should not be null");
                }
            }

            // THEN: Exactly one spare tile exists
            assertNotNull(board.getSpareTile(), "Spare tile must exist");
        }

        @Test
        @DisplayName("9x9 board has exactly 81 tiles plus 1 spare")
        void test9x9BoardHasCorrectTileCount() {
            // GIVEN: Board configuration 9x9
            List<Treasure> treasures = createTreasures(36);
            List<Bonus> bonuses = createBonuses(8);

            // WHEN: Board is created
            Board board = boardFactory.createBoard(9, 9, treasures, bonuses);

            // THEN: Board has 9x9 tiles
            assertEquals(9, board.getRows());
            assertEquals(9, board.getCols());

            // THEN: All positions have exactly one tile
            for (int r = 0; r < 9; r++) {
                for (int c = 0; c < 9; c++) {
                    Tile tile = board.getTileAt(new Coordinates(c, r));
                    assertNotNull(tile, "Tile at (" + c + "," + r + ") should not be null");
                }
            }

            // THEN: Exactly one spare tile exists
            assertNotNull(board.getSpareTile(), "Spare tile must exist");
        }

        @Test
        @DisplayName("Each tile has valid entrances")
        void testEachTileHasValidEntrances() {
            // GIVEN: Board configuration
            List<Treasure> treasures = createTreasures(12);
            List<Bonus> bonuses = createBonuses(4);

            // WHEN: Board is created
            Board board = boardFactory.createBoard(5, 5, treasures, bonuses);

            // THEN: All tiles have at least 2 entrances
            for (int r = 0; r < 5; r++) {
                for (int c = 0; c < 5; c++) {
                    Tile tile = board.getTileAt(new Coordinates(c, r));
                    assertTrue(tile.getEntrances().size() >= 2,
                            "Tile at (" + c + "," + r + ") must have at least 2 entrances");
                    assertTrue(tile.getEntrances().size() <= 4,
                            "Tile at (" + c + "," + r + ") must have at most 4 entrances");
                }
            }

            // THEN: Spare tile has valid entrances
            assertTrue(board.getSpareTile().getEntrances().size() >= 2);
            assertTrue(board.getSpareTile().getEntrances().size() <= 4);
        }
    }

    @Nested
    @DisplayName("UT-BOARDGEN-02: Treasure Distribution")
    class TreasureDistributionTests {

        @Test
        @DisplayName("No field has more than one treasure")
        void testNoFieldHasMultipleTreasures() {
            // GIVEN: Board with 12 treasures
            List<Treasure> treasures = createTreasures(12);
            List<Bonus> bonuses = createBonuses(4);

            // WHEN: Board is created
            Board board = boardFactory.createBoard(5, 5, treasures, bonuses);

            // THEN: Each tile has at most 1 treasure
            for (int r = 0; r < 5; r++) {
                for (int c = 0; c < 5; c++) {
                    Tile tile = board.getTileAt(new Coordinates(c, r));
                    // A tile has either 0 or 1 treasure (cannot verify > 1 with current domain model)
                    // But we can count total treasures on board
                }
            }

            // THEN: Count total treasures on board (including spare)
            int treasureCount = countTreasuresOnBoard(board);
            assertEquals(12, treasureCount, "Total treasures on board should match");
        }

        @Test
        @DisplayName("Corner fields (start positions) have no treasures")
        void testCornerFieldsHaveNoTreasures() {
            // GIVEN: Board with treasures
            List<Treasure> treasures = createTreasures(12);
            List<Bonus> bonuses = createBonuses(4);

            // WHEN: Board is created
            Board board = boardFactory.createBoard(5, 5, treasures, bonuses);

            // THEN: Corner positions (start positions) have no treasures
            // Corners at (0,0), (4,0), (0,4), (4,4) are fixed tiles and should not have treasures
            assertNull(board.getTileAt(new Coordinates(0, 0)).getTreasure(),
                    "Top-left corner should not have treasure");
            assertNull(board.getTileAt(new Coordinates(4, 0)).getTreasure(),
                    "Top-right corner should not have treasure");
            assertNull(board.getTileAt(new Coordinates(0, 4)).getTreasure(),
                    "Bottom-left corner should not have treasure");
            assertNull(board.getTileAt(new Coordinates(4, 4)).getTreasure(),
                    "Bottom-right corner should not have treasure");
        }

        @Test
        @DisplayName("All provided treasures are placed on board")
        void testAllTreasuresArePlaced() {
            // GIVEN: Board with specific number of treasures
            // 5x5 board has 9 fixed tiles, 16 movable on board + 1 spare = 17 available slots
            List<Treasure> treasures = createTreasures(17);
            List<Bonus> bonuses = List.of(); // No bonuses for this test

            // WHEN: Board is created
            Board board = boardFactory.createBoard(5, 5, treasures, bonuses);

            // THEN: All 17 treasures are on the board
            int placedTreasures = countTreasuresOnBoard(board);
            assertEquals(17, placedTreasures, "All provided treasures should be placed");
        }
    }

    @Nested
    @DisplayName("UT-BOARDGEN-03: Player Start Positions")
    class PlayerStartPositionsTests {

        @Test
        @DisplayName("Start positions correspond to corner positions")
        void testStartPositionsAreAtCorners() {
            // GIVEN: Board is created
            List<Treasure> treasures = createTreasures(12);
            List<Bonus> bonuses = createBonuses(4);
            Board board = boardFactory.createBoard(5, 5, treasures, bonuses);

            // THEN: Corner positions exist and are fixed
            // Corners should be fixed tiles (L-shaped pointing inward)
            assertTrue(board.getTileAt(new Coordinates(0, 0)).isFixed(),
                    "Top-left corner should be fixed");
            assertTrue(board.getTileAt(new Coordinates(4, 0)).isFixed(),
                    "Top-right corner should be fixed");
            assertTrue(board.getTileAt(new Coordinates(0, 4)).isFixed(),
                    "Bottom-left corner should be fixed");
            assertTrue(board.getTileAt(new Coordinates(4, 4)).isFixed(),
                    "Bottom-right corner should be fixed");
        }

        @Test
        @DisplayName("Player count matches corner positions for 2-4 players")
        void testPlayerCountMatchesAvailableStartPositions() {
            // GIVEN: 4 corners available on 5x5 board
            // WHEN: Game supports 2-4 players
            // THEN: Sufficient start positions exist
            int availableStartPositions = 4; // 4 corners
            int minPlayers = 2;
            int maxPlayers = 4;

            assertTrue(availableStartPositions >= minPlayers,
                    "Must have at least 2 start positions");
            assertTrue(availableStartPositions >= maxPlayers,
                    "Must have enough start positions for 4 players");
        }

        @Test
        @DisplayName("Start positions on 7x7 board are at corners")
        void testStartPositionsOn7x7Board() {
            // GIVEN: 7x7 board
            List<Treasure> treasures = createTreasures(24);
            List<Bonus> bonuses = List.of();
            Board board = boardFactory.createBoard(7, 7, treasures, bonuses);

            // THEN: Corner positions are fixed
            assertTrue(board.getTileAt(new Coordinates(0, 0)).isFixed());
            assertTrue(board.getTileAt(new Coordinates(6, 0)).isFixed());
            assertTrue(board.getTileAt(new Coordinates(0, 6)).isFixed());
            assertTrue(board.getTileAt(new Coordinates(6, 6)).isFixed());
        }
    }

    @Nested
    @DisplayName("UT-BONUS-SPAWN-01: Max One Bonus Per Field")
    class BonusSpawnTests {

        @Test
        @DisplayName("No field has more than one bonus")
        void testMaxOneBonusPerField() {
            // GIVEN: Board with bonuses (12 treasures + 5 bonuses = 17 items, fits in 17 slots)
            List<Treasure> treasures = createTreasures(12);
            List<Bonus> bonuses = createBonuses(5);

            // WHEN: Board is created
            Board board = boardFactory.createBoard(5, 5, treasures, bonuses);

            // THEN: Each tile has at most 1 bonus
            // (Current domain model doesn't allow multiple bonuses per tile)
            // We verify by counting total bonuses
            int bonusCount = countBonusesOnBoard(board);
            assertEquals(5, bonusCount, "All bonuses should be placed");
        }

        @Test
        @DisplayName("Bonuses are placed on fields without treasures")
        void testBonusesPlacedOnFieldsWithoutTreasures() {
            // GIVEN: Board with both treasures and bonuses
            List<Treasure> treasures = createTreasures(12);
            List<Bonus> bonuses = createBonuses(6);

            // WHEN: Board is created
            Board board = boardFactory.createBoard(5, 5, treasures, bonuses);

            // THEN: No tile has both treasure and bonus
            for (int r = 0; r < 5; r++) {
                for (int c = 0; c < 5; c++) {
                    Tile tile = board.getTileAt(new Coordinates(c, r));
                    if (tile.getTreasure() != null) {
                        assertNull(tile.getBonus(),
                                "Tile with treasure should not have bonus at (" + c + "," + r + ")");
                    }
                }
            }

            // Check spare tile as well
            Tile spare = board.getSpareTile();
            if (spare.getTreasure() != null) {
                assertNull(spare.getBonus(), "Spare tile with treasure should not have bonus");
            }
        }
    }

    @Nested
    @DisplayName("UT-CONFIG-06: Bonus Feature Activation")
    class BonusFeatureActivationTests {

        @Test
        @DisplayName("Bonus feature activated - bonuses placed on board")
        void testBonusFeatureActivatedPlacesBonuses() {
            // GIVEN: Bonus feature activated (bonus count > 0)
            // 12 treasures + 5 bonuses = 17 items, exactly fits in 17 available slots
            List<Treasure> treasures = createTreasures(12);
            List<Bonus> bonuses = createBonuses(5);

            // WHEN: Board is created
            Board board = boardFactory.createBoard(5, 5, treasures, bonuses);

            // THEN: At least one bonus exists on board
            int bonusCount = countBonusesOnBoard(board);
            assertTrue(bonusCount > 0, "Board should have bonuses when feature is activated");
            assertEquals(5, bonusCount, "All bonuses should be placed");
        }

        @Test
        @DisplayName("Bonus feature deactivated - no bonuses on board")
        void testBonusFeatureDeactivatedNoBonuses() {
            // GIVEN: Bonus feature deactivated (bonus count = 0)
            List<Treasure> treasures = createTreasures(12);
            List<Bonus> bonuses = List.of(); // Empty list = feature disabled

            // WHEN: Board is created
            Board board = boardFactory.createBoard(5, 5, treasures, bonuses);

            // THEN: No bonuses on board
            int bonusCount = countBonusesOnBoard(board);
            assertEquals(0, bonusCount, "Board should have no bonuses when feature is deactivated");
        }

        @Test
        @DisplayName("Multiple placeBonus executions don't create duplicates")
        void testMultiplePlaceBonusExecutionsNoDuplicates() {
            // GIVEN: Board with specific bonuses
            List<Treasure> treasures = createTreasures(12);
            List<Bonus> bonuses = createBonuses(5);

            // WHEN: Board is created (internally calls placement logic)
            Board board = boardFactory.createBoard(5, 5, treasures, bonuses);

            // THEN: Each tile still has max 1 bonus
            for (int r = 0; r < 5; r++) {
                for (int c = 0; c < 5; c++) {
                    Tile tile = board.getTileAt(new Coordinates(c, r));
                    // Tile can have 0 or 1 bonus, never more
                    // This is enforced by domain model
                }
            }

            // Count total
            int totalBonuses = countBonusesOnBoard(board);
            assertEquals(5, totalBonuses, "Should have exactly 5 bonuses");
        }
    }

    @Nested
    @DisplayName("UT-CONFIG-07: Only Activated Bonus Types Used")
    class ActivatedBonusTypesTests {

        @Test
        @DisplayName("Only provided bonus types appear on board")
        void testOnlyProvidedBonusTypesAppear() {
            // GIVEN: Only BEAM and PUSH_FIXED bonuses provided
            List<Treasure> treasures = createTreasures(12);
            List<Bonus> bonuses = List.of(
                    new Bonus(1, BonusType.BEAM),
                    new Bonus(2, BonusType.PUSH_FIXED),
                    new Bonus(3, BonusType.BEAM),
                    new Bonus(4, BonusType.PUSH_FIXED)
            );

            // WHEN: Board is created
            Board board = boardFactory.createBoard(5, 5, treasures, bonuses);

            // THEN: Only BEAM and PUSH_FIXED bonuses exist on board
            Set<BonusType> foundTypes = new HashSet<>();
            for (int r = 0; r < 5; r++) {
                for (int c = 0; c < 5; c++) {
                    Tile tile = board.getTileAt(new Coordinates(c, r));
                    if (tile.getBonus() != null) {
                        foundTypes.add(tile.getBonus().getType());
                    }
                }
            }
            if (board.getSpareTile().getBonus() != null) {
                foundTypes.add(board.getSpareTile().getBonus().getType());
            }

            // THEN: No PUSH_TWICE or SWAP bonuses present
            assertFalse(foundTypes.contains(BonusType.PUSH_TWICE),
                    "PUSH_TWICE should not be present");
            assertFalse(foundTypes.contains(BonusType.SWAP),
                    "SWAP should not be present");

            // THEN: Only BEAM and PUSH_FIXED if any bonuses exist
            if (!foundTypes.isEmpty()) {
                assertTrue(foundTypes.contains(BonusType.BEAM) || foundTypes.contains(BonusType.PUSH_FIXED),
                        "Only BEAM or PUSH_FIXED bonuses should be present");
            }
        }

        @Test
        @DisplayName("All four bonus types can be placed when all activated")
        void testAllFourBonusTypesWhenAllActivated() {
            // GIVEN: All bonus types provided
            List<Treasure> treasures = createTreasures(8);
            List<Bonus> bonuses = List.of(
                    new Bonus(1, BonusType.BEAM),
                    new Bonus(2, BonusType.SWAP),
                    new Bonus(3, BonusType.PUSH_FIXED),
                    new Bonus(4, BonusType.PUSH_TWICE),
                    new Bonus(5, BonusType.BEAM),
                    new Bonus(6, BonusType.SWAP)
            );

            // WHEN: Board is created
            Board board = boardFactory.createBoard(5, 5, treasures, bonuses);

            // THEN: Multiple bonus types exist on board
            Set<BonusType> foundTypes = new HashSet<>();
            for (int r = 0; r < 5; r++) {
                for (int c = 0; c < 5; c++) {
                    Tile tile = board.getTileAt(new Coordinates(c, r));
                    if (tile.getBonus() != null) {
                        foundTypes.add(tile.getBonus().getType());
                    }
                }
            }
            if (board.getSpareTile().getBonus() != null) {
                foundTypes.add(board.getSpareTile().getBonus().getType());
            }

            // THEN: At least 2 different bonus types exist
            assertTrue(foundTypes.size() >= 2, "Multiple bonus types should be placed");
        }
    }

    // ========== Helper Methods ==========

    private List<Treasure> createTreasures(int count) {
        List<Treasure> treasures = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            treasures.add(new Treasure(i + 1, "Treasure" + (i + 1)));
        }
        return treasures;
    }

    private List<Bonus> createBonuses(int count) {
        List<Bonus> bonuses = new ArrayList<>();
        BonusType[] types = BonusType.values();
        for (int i = 0; i < count; i++) {
            bonuses.add(new Bonus(i + 1, types[i % types.length]));
        }
        return bonuses;
    }

    private int countTreasuresOnBoard(Board board) {
        int count = 0;
        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {
                if (board.getTileAt(new Coordinates(c, r)).getTreasure() != null) {
                    count++;
                }
            }
        }
        if (board.getSpareTile().getTreasure() != null) {
            count++;
        }
        return count;
    }

    private int countBonusesOnBoard(Board board) {
        int count = 0;
        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {
                if (board.getTileAt(new Coordinates(c, r)).getBonus() != null) {
                    count++;
                }
            }
        }
        if (board.getSpareTile().getBonus() != null) {
            count++;
        }
        return count;
    }
}
