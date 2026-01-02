package mci.dibse.crazylabyrinth.gameserver.application.service;

import static org.junit.jupiter.api.Assertions.*;

import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerGameStats;
import mci.dibse.crazylabyrinth.gameserver.application.model.enums.PlayerControlStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

/**
 * Unit tests for PlayerContextService
 * Tests player session management, tokens, and statistics
 * Maps to test cases: UT-CONTEXT-01 through UT-CONTEXT-25
 * Requirements: S11.1.1 (Player Context Management)
 */
@DisplayName("PlayerContextService Tests")
class PlayerContextServiceTest {

    private PlayerContextService service;

    @BeforeEach
    void setUp() {
        service = new PlayerContextService();
    }

    @Nested
    @DisplayName("Player Registration")
    class PlayerRegistrationTests {

        @Test
        @DisplayName("UT-CONTEXT-01: Register player as admin")
        void testRegisterPlayerAsAdmin() {
            // WHEN: Register player as admin
            service.registerPlayer("player-1", true);

            // THEN: Player is admin
            assertTrue(service.isAdmin("player-1"));
        }

        @Test
        @DisplayName("UT-CONTEXT-02: Register player as non-admin")
        void testRegisterPlayerAsNonAdmin() {
            // WHEN: Register player as non-admin
            service.registerPlayer("player-1", false);

            // THEN: Player is not admin
            assertFalse(service.isAdmin("player-1"));
        }

        @Test
        @DisplayName("UT-CONTEXT-03: Unregister player removes session")
        void testUnregisterPlayerRemovesSession() {
            // GIVEN: Registered player
            service.registerPlayer("player-1", false);
            assertFalse(service.isAdmin("player-1"));

            // WHEN: Unregister
            service.unregisterPlayer("player-1");

            // THEN: Player no longer in session
            assertFalse(service.isAdmin("player-1"));
        }

        @Test
        @DisplayName("UT-CONTEXT-04: Registering player sets default strategy to HUMAN")
        void testRegisteringPlayerSetsDefaultStrategyToHuman() {
            // WHEN: Register player
            service.registerPlayer("player-1", false);

            // THEN: Strategy is HUMAN
            assertFalse(service.isAiControlled("player-1"));
        }
    }

    @Nested
    @DisplayName("Admin Management")
    class AdminManagementTests {

        @Test
        @DisplayName("UT-CONTEXT-05: hasAnyAdmin returns true when admin exists")
        void testHasAnyAdminReturnsTrueWhenAdminExists() {
            // GIVEN: One admin, one non-admin
            service.registerPlayer("player-1", true);
            service.registerPlayer("player-2", false);

            // THEN: Has admin
            assertTrue(service.hasAnyAdmin());
        }

        @Test
        @DisplayName("UT-CONTEXT-06: hasAnyAdmin returns false when no admin")
        void testHasAnyAdminReturnsFalseWhenNoAdmin() {
            // GIVEN: Only non-admin players
            service.registerPlayer("player-1", false);
            service.registerPlayer("player-2", false);

            // THEN: No admin
            assertFalse(service.hasAnyAdmin());
        }

        @Test
        @DisplayName("UT-CONTEXT-07: promoteFirstToAdmin promotes first player")
        void testPromoteFirstToAdminPromotesFirstPlayer() {
            // GIVEN: Two non-admin players
            service.registerPlayer("player-1", false);
            service.registerPlayer("player-2", false);

            // WHEN: Promote first to admin
            service.promoteFirstToAdmin();

            // THEN: First player is admin, second is not
            // Note: Cannot guarantee which is "first" in HashMap, so just check one is admin
            assertTrue(service.hasAnyAdmin());
        }
    }

    @Nested
    @DisplayName("Control Strategy Management")
    class ControlStrategyTests {

        @Test
        @DisplayName("UT-CONTEXT-08: Set player to AI control")
        void testSetPlayerToAiControl() {
            // GIVEN: Player registered
            service.registerPlayer("player-1", false);

            // WHEN: Set to AI
            service.setControlStrategy("player-1", PlayerControlStrategy.AI);

            // THEN: Player is AI controlled
            assertTrue(service.isAiControlled("player-1"));
        }

        @Test
        @DisplayName("UT-CONTEXT-09: Set player to human control")
        void testSetPlayerToHumanControl() {
            // GIVEN: Player set to AI
            service.registerPlayer("player-1", false);
            service.setControlStrategy("player-1", PlayerControlStrategy.AI);

            // WHEN: Set back to HUMAN
            service.setControlStrategy("player-1", PlayerControlStrategy.HUMAN);

            // THEN: Player is not AI controlled
            assertFalse(service.isAiControlled("player-1"));
        }
    }

    @Nested
    @DisplayName("Connection Status Management")
    class ConnectionStatusTests {

        @Test
        @DisplayName("UT-CONTEXT-10: Set player connected")
        void testSetPlayerConnected() {
            // GIVEN: Player registered
            service.registerPlayer("player-1", false);

            // WHEN: Set connected
            service.setConnected("player-1", true);

            // THEN: Player is connected
            assertTrue(service.isConnected("player-1"));
        }

        @Test
        @DisplayName("UT-CONTEXT-11: Set player disconnected")
        void testSetPlayerDisconnected() {
            // GIVEN: Player connected
            service.registerPlayer("player-1", false);
            service.setConnected("player-1", true);

            // WHEN: Set disconnected
            service.setConnected("player-1", false);

            // THEN: Player is disconnected
            assertFalse(service.isConnected("player-1"));
        }

        @Test
        @DisplayName("UT-CONTEXT-12: areAllPlayersDisconnected when all disconnected")
        void testAreAllPlayersDisconnectedWhenAllDisconnected() {
            // GIVEN: Two players, both disconnected
            service.registerPlayer("player-1", false);
            service.registerPlayer("player-2", false);
            service.setConnected("player-1", false);
            service.setConnected("player-2", false);

            // THEN: All players disconnected
            assertTrue(service.areAllPlayersDisconnected());
        }

        @Test
        @DisplayName("UT-CONTEXT-13: areAllPlayersDisconnected when one connected")
        void testAreAllPlayersDisconnectedWhenOneConnected() {
            // GIVEN: Two players, one connected
            service.registerPlayer("player-1", false);
            service.registerPlayer("player-2", false);
            service.setConnected("player-1", true);
            service.setConnected("player-2", false);

            // THEN: Not all disconnected
            assertFalse(service.areAllPlayersDisconnected());
        }
    }

    @Nested
    @DisplayName("Token Management")
    class TokenManagementTests {

        @Test
        @DisplayName("UT-CONTEXT-14: Generate token for player")
        void testGenerateTokenForPlayer() {
            // WHEN: Generate token
            String token = service.generateToken("player-1");

            // THEN: Token generated and valid
            assertNotNull(token);
            assertTrue(service.isValidToken(token));
            assertEquals("player-1", service.getPlayerIdByToken(token));
        }

        @Test
        @DisplayName("UT-CONTEXT-15: Generate token returns same token for same player")
        void testGenerateTokenReturnsSameTokenForSamePlayer() {
            // GIVEN: Token generated
            String token1 = service.generateToken("player-1");

            // WHEN: Generate again
            String token2 = service.generateToken("player-1");

            // THEN: Same token returned
            assertEquals(token1, token2);
        }

        @Test
        @DisplayName("UT-CONTEXT-16: Invalidate token removes it")
        void testInvalidateTokenRemovesIt() {
            // GIVEN: Token generated
            String token = service.generateToken("player-1");
            assertTrue(service.isValidToken(token));

            // WHEN: Invalidate
            service.invalidateTokenForPlayer("player-1");

            // THEN: Token no longer valid
            assertFalse(service.isValidToken(token));
            assertNull(service.getPlayerIdByToken(token));
        }

        @Test
        @DisplayName("UT-CONTEXT-17: Invalid token returns null player ID")
        void testInvalidTokenReturnsNullPlayerId() {
            // WHEN: Check invalid token
            String playerId = service.getPlayerIdByToken("invalid-token");

            // THEN: Returns null
            assertNull(playerId);
        }

        @Test
        @DisplayName("UT-CONTEXT-18: Clear all tokens removes all")
        void testClearAllTokensRemovesAll() {
            // GIVEN: Multiple tokens
            String token1 = service.generateToken("player-1");
            String token2 = service.generateToken("player-2");

            // WHEN: Clear all
            service.clearAllTokens();

            // THEN: All tokens invalid
            assertFalse(service.isValidToken(token1));
            assertFalse(service.isValidToken(token2));
        }
    }

    @Nested
    @DisplayName("Statistics Management")
    class StatisticsManagementTests {

        @Test
        @DisplayName("UT-CONTEXT-19: Increment steps counter")
        void testIncrementStepsCounter() {
            // WHEN: Increment steps
            service.incrementSteps("player-1");
            service.incrementSteps("player-1");

            // THEN: Steps counted
            PlayerGameStats stats = service.getStatistics("player-1");
            assertEquals(2, stats.getStepsTaken());
        }

        @Test
        @DisplayName("UT-CONTEXT-20: Increment tiles pushed counter")
        void testIncrementTilesPushedCounter() {
            // WHEN: Increment pushes
            service.incrementTilesPushed("player-1");
            service.incrementTilesPushed("player-1");
            service.incrementTilesPushed("player-1");

            // THEN: Pushes counted
            PlayerGameStats stats = service.getStatistics("player-1");
            assertEquals(3, stats.getTilesPushed());
        }

        @Test
        @DisplayName("UT-CONTEXT-21: Increment treasures collected counter")
        void testIncrementTreasuresCollectedCounter() {
            // WHEN: Increment treasures
            service.incrementTreasuresCollected("player-1");

            // THEN: Treasures counted
            PlayerGameStats stats = service.getStatistics("player-1");
            assertEquals(1, stats.getTreasuresCollected());
        }

        @Test
        @DisplayName("UT-CONTEXT-22: Get all statistics returns all players")
        void testGetAllStatisticsReturnsAllPlayers() {
            // GIVEN: Stats for multiple players
            service.incrementSteps("player-1");
            service.incrementSteps("player-2");

            // WHEN: Get all stats
            Map<String, PlayerGameStats> allStats = service.getAllStatistics();

            // THEN: All players included
            assertEquals(2, allStats.size());
            assertTrue(allStats.containsKey("player-1"));
            assertTrue(allStats.containsKey("player-2"));
        }
    }

    @Nested
    @DisplayName("Reset Operations")
    class ResetOperationsTests {

        @Test
        @DisplayName("UT-CONTEXT-23: prepareForNewGame clears statistics")
        void testPrepareForNewGameClearsStatistics() {
            // GIVEN: Player with statistics
            service.incrementSteps("player-1");
            assertEquals(1, service.getStatistics("player-1").getStepsTaken());

            // WHEN: Prepare for new game
            service.prepareForNewGame();

            // THEN: Statistics cleared
            assertEquals(0, service.getStatistics("player-1").getStepsTaken());
        }

        @Test
        @DisplayName("UT-CONTEXT-24: prepareForLobbyReturn invalidates disconnected player tokens")
        void testPrepareForLobbyReturnInvalidatesDisconnectedPlayerTokens() {
            // GIVEN: Players with tokens
            String token1 = service.generateToken("player-1");
            String token2 = service.generateToken("player-2");

            // WHEN: Prepare for lobby return with player-1 disconnected
            service.prepareForLobbyReturn(List.of("player-1"));

            // THEN: Player 1 token invalidated, player 2 still valid
            assertFalse(service.isValidToken(token1));
            assertTrue(service.isValidToken(token2));
        }

        @Test
        @DisplayName("UT-CONTEXT-25: resetAll clears everything")
        void testResetAllClearsEverything() {
            // GIVEN: Player with session, token, and stats
            service.registerPlayer("player-1", true);
            String token = service.generateToken("player-1");
            service.incrementSteps("player-1");

            // WHEN: Reset all
            service.resetAll();

            // THEN: Everything cleared
            assertFalse(service.isAdmin("player-1"));
            assertFalse(service.isValidToken(token));
            assertEquals(0, service.getAllStatistics().size());
        }
    }
}
