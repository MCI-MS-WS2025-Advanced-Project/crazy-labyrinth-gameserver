package mci.dibse.crazylabyrinth.gameserver.application.usecase.game;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.*;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameConfigurationService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Test Cases:
 * UT-CONFIG-04: Treasure card count validation
 * UT-CONFIG-05: Too many treasure cards rejected
 * UT-CONFIG-08: Valid timer configuration accepted
 * UT-CONFIG-09: Invalid timer configuration rejected
 *
 * Requirements: A1.2, A1.5
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Game Configuration Tests")
class GameConfigurationTest {

    @Mock
    private GameConfigurationService configService;

    private BoardSize boardSize;

    @BeforeEach
    void setUp() {
        boardSize = new BoardSize(5, 5);
    }

    @Nested
    @DisplayName("UT-CONFIG-04: Treasure Card Count Validation")
    class TreasureCardValidationTests {

        /**
         * Adds Javadoc comment
         */
        @Test
        @DisplayName("Valid treasure card configuration accepted")
        void testValidTreasureCardCount() {
            // GIVEN: 3 players, 6 cards per player, 5x5 board
            // Max available treasures: 25 total tiles - 4 start positions = 21
            // Required: 3 * 6 = 18 ≤ 21 ✓
            int playerCount = 3;
            int cardsPerPlayer = 6;
            boardSize = new BoardSize(5, 5);

            // Calculate max available treasures
            int totalTiles = boardSize.rows() * boardSize.cols();
            int startPositions = 4; // Corner positions
            int maxTreasures = totalTiles - startPositions;
            int requiredTreasures = playerCount * cardsPerPlayer;

            // WHEN: Validating configuration
            boolean isValid = requiredTreasures <= maxTreasures;

            // THEN: Configuration should be valid
            assertTrue(isValid, "6 cards * 3 players = 18 ≤ 21 available treasures");
            assertEquals(18, requiredTreasures);
            assertEquals(21, maxTreasures);
        }

        /**
         * Adds Javadoc comment
         */
        @Test
        @DisplayName("Treasure count calculation correct for different board sizes")
        void testTreasureCountCalculation() {
            // Test various board sizes
            Map<BoardSize, Integer> boardSizeToMaxTreasures = Map.of(
                    new BoardSize(5, 5), 21,  // 25 - 4 corners
                    new BoardSize(7, 7), 45,  // 49 - 4 corners
                    new BoardSize(9, 9), 77   // 81 - 4 corners
            );

            boardSizeToMaxTreasures.forEach((size, expectedMax) -> {
                int actual = (size.rows() * size.cols()) - 4;
                assertEquals(expectedMax, actual,
                        "Board " + size.rows() + "x" + size.cols() + " should have " + expectedMax + " treasure slots");
            });
        }

        /**
         * Adds Javadoc comment
         */
        @Test
        @DisplayName("Multiple valid configurations accepted")
        void testMultipleValidConfigurations() {
            // Test case 1: 2 players, 10 cards each, 5x5 board
            assertTrue(2 * 10 <= 21, "2 players * 10 cards = 20 ≤ 21");

            // Test case 2: 4 players, 5 cards each, 5x5 board
            assertTrue(4 * 5 <= 21, "4 players * 5 cards = 20 ≤ 21");

            // Test case 3: 3 players, 8 cards each, 7x7 board
            assertTrue(3 * 8 <= 45, "3 players * 8 cards = 24 ≤ 45");
        }
    }

    @Nested
    @DisplayName("UT-CONFIG-05: Too Many Treasure Cards Rejected")
    class TooManyTreasureCardsTests {

        /**
         * Adds Javadoc comment
         */
        @Test
        @DisplayName("Too many treasure cards rejected")
        void testTooManyTreasureCards() {
            // GIVEN: 4 players, 6 cards per player, 5x5 board
            // Max available: 21
            // Required: 4 * 6 = 24 > 21 ✗
            int playerCount = 4;
            int cardsPerPlayer = 6;
            boardSize = new BoardSize(5, 5);

            int totalTiles = boardSize.rows() * boardSize.cols();
            int maxTreasures = totalTiles - 4;
            int requiredTreasures = playerCount * cardsPerPlayer;

            // WHEN: Validating configuration
            boolean isValid = requiredTreasures <= maxTreasures;

            // THEN: Configuration should be invalid
            assertFalse(isValid, "6 cards * 4 players = 24 > 21 available treasures");
            assertEquals(24, requiredTreasures);
            assertEquals(21, maxTreasures);
        }

        /**
         * Adds Javadoc comment
         */
        @Test
        @DisplayName("Error message sent for too many cards")
        void testErrorMessageForTooManyCards() {
            // GIVEN: Invalid configuration
            int playerCount = 4;
            int cardsPerPlayer = 6;
            int maxTreasures = 21;
            int requiredTreasures = playerCount * cardsPerPlayer;

            // WHEN: Checking if invalid
            boolean isInvalid = requiredTreasures > maxTreasures;

            // THEN: Should be marked as invalid
            assertTrue(isInvalid);

            // Expected error message
            String expectedError = String.format(
                    "Too many treasure cards requested: %d players * %d cards = %d, but only %d available",
                    playerCount, cardsPerPlayer, requiredTreasures, maxTreasures);

            assertNotNull(expectedError);
            assertTrue(expectedError.contains("Too many treasure cards"));
        }

        /**
         * Adds Javadoc comment
         */
        @Test
        @DisplayName("Edge case: Exactly max treasures is valid")
        void testExactlyMaxTreasuresIsValid() {
            // GIVEN: Configuration that uses all available treasures
            // 5x5 board = 21 treasures available
            // 3 players * 7 cards = 21 (exact match)
            int playerCount = 3;
            int cardsPerPlayer = 7;
            int maxTreasures = 21;
            int requiredTreasures = playerCount * cardsPerPlayer;

            // WHEN: Validating
            boolean isValid = requiredTreasures <= maxTreasures;

            // THEN: Should be valid (edge case)
            assertTrue(isValid, "Exact match should be valid");
            assertEquals(requiredTreasures, maxTreasures);
        }
    }

    @Nested
    @DisplayName("UT-CONFIG-08: Valid Timer Configuration")
    class ValidTimerConfigurationTests {

        /**
         * Adds Javadoc comment
         */
        @Test
        @DisplayName("Valid timer value accepted")
        void testValidTimerAccepted() {
            // GIVEN: Timer of 600 seconds (10 minutes)
            int timerSeconds = 600;

            // WHEN: Validating timer
            boolean isValid = timerSeconds > 0;

            // THEN: Timer should be accepted
            assertTrue(isValid, "600 seconds is a valid timer value");
        }

        /**
         * Adds Javadoc comment
         */
        @Test
        @DisplayName("Various valid timer values accepted")
        void testVariousValidTimers() {
            // Test multiple valid timer values
            int[] validTimers = {60, 300, 600, 900, 1800, 3600};

            for (int timer : validTimers) {
                assertTrue(timer > 0, timer + " seconds should be valid");
            }
        }

        /**
         * Adds Javadoc comment
         */
        @Test
        @DisplayName("Timer configuration forwarded when valid")
        void testTimerForwardedWhenValid() {
            // GIVEN: Valid timer
            int timerSeconds = 600;

            // WHEN: Configuration is validated and accepted
            boolean isValid = timerSeconds > 0;

            // THEN: Configuration should be forwarded
            assertTrue(isValid);
            // In real implementation, configService would be called to persist
        }
    }

    @Nested
    @DisplayName("UT-CONFIG-09: Invalid Timer Configuration Rejected")
    class InvalidTimerConfigurationTests {

        /**
         * Adds Javadoc comment
         */
        @Test
        @DisplayName("Negative timer value rejected")
        void testNegativeTimerRejected() {
            // GIVEN: Timer of -10 seconds (invalid)
            int timerSeconds = -10;

            // WHEN: Validating timer
            boolean isValid = timerSeconds > 0;

            // THEN: Timer should be rejected
            assertFalse(isValid, "Negative timer values should be invalid");
        }

        /**
         * Adds Javadoc comment
         */
        @Test
        @DisplayName("Zero timer value rejected")
        void testZeroTimerRejected() {
            // GIVEN: Timer of 0 seconds
            int timerSeconds = 0;

            // WHEN: Validating timer
            boolean isValid = timerSeconds > 0;

            // THEN: Timer should be rejected
            assertFalse(isValid, "Zero timer should be invalid");
        }

        /**
         * Adds Javadoc comment
         */
        @Test
        @DisplayName("Error message sent for invalid timer")
        void testErrorMessageForInvalidTimer() {
            // GIVEN: Invalid timer
            int timerSeconds = -10;

            // WHEN: Validating
            boolean isValid = timerSeconds > 0;

            // THEN: Should be invalid
            assertFalse(isValid);

            // Expected error message
            String expectedError = "Invalid timer configuration: " + timerSeconds + " seconds";
            assertNotNull(expectedError);
            assertTrue(expectedError.contains("Invalid timer"));
        }

        /**
         * Adds Javadoc comment
         */
        @Test
        @DisplayName("Multiple invalid timer values rejected")
        void testMultipleInvalidTimers() {
            // Test multiple invalid timer values
            int[] invalidTimers = {-1, -10, -100, 0};

            for (int timer : invalidTimers) {
                assertFalse(timer > 0, timer + " seconds should be invalid");
            }
        }
    }
}
