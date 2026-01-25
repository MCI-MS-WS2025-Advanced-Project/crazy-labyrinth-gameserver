package mci.dibse.crazylabyrinth.gameserver.application.mapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.TestDataBuilder;
import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerWithSessionState;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerContextService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.PlayerColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

/**
 * Unit tests for PlayerStateAssembler
 * Verifies correct enrichment of domain Player objects with session state
 * Maps to test cases: UT-ASSEMBLER-01 through UT-ASSEMBLER-06
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PlayerStateAssembler Tests")
class PlayerStateAssemblerTest {

    @Mock
    private PlayerContextService playerContextService;

    private PlayerStateAssembler playerStateAssembler;

    @BeforeEach
    void setUp() {
        playerStateAssembler = new PlayerStateAssembler(playerContextService);
    }

    @Nested
    @DisplayName("Single Player Enrichment")
    class SinglePlayerEnrichment {

        /**
         * UT-ASSEMBLER-01: Enriches player with admin, AI, and connected states
         */
        @Test
        @DisplayName("UT-ASSEMBLER-01: Enriches player with all session states")
        void testEnrichPlayerWithSessionState() {
            // GIVEN: A domain player
            Player player = TestDataBuilder.createPlayer("player1", "TestPlayer", PlayerColor.RED);

            // Mock PlayerContextService responses
            when(playerContextService.isAdmin("player1")).thenReturn(true);
            when(playerContextService.isConnected("player1")).thenReturn(true);
            when(playerContextService.isAiControlled("player1")).thenReturn(false);

            // WHEN: Enriching player with session state
            PlayerWithSessionState enriched = playerStateAssembler.toPlayerWithSessionState(player);

            // THEN: Enriched player has correct session state
            assertNotNull(enriched);
            assertEquals(player, enriched.getPlayer());
            assertTrue(enriched.isAdmin());
            assertTrue(enriched.isConnected());
            assertFalse(enriched.isAiControlled());
        }

        /**
         * UT-ASSEMBLER-02: Enriches non-admin, disconnected player
         */
        @Test
        @DisplayName("UT-ASSEMBLER-02: Enriches non-admin disconnected player")
        void testEnrichNonAdminDisconnectedPlayer() {
            // GIVEN: A domain player
            Player player = TestDataBuilder.createPlayer("player2", "Player2", PlayerColor.BLUE);

            // Mock PlayerContextService responses
            when(playerContextService.isAdmin("player2")).thenReturn(false);
            when(playerContextService.isConnected("player2")).thenReturn(false);
            when(playerContextService.isAiControlled("player2")).thenReturn(false);

            // WHEN: Enriching player with session state
            PlayerWithSessionState enriched = playerStateAssembler.toPlayerWithSessionState(player);

            // THEN: Enriched player has correct session state
            assertNotNull(enriched);
            assertEquals(player, enriched.getPlayer());
            assertFalse(enriched.isAdmin());
            assertFalse(enriched.isConnected());
            assertFalse(enriched.isAiControlled());
        }

        /**
         * UT-ASSEMBLER-03: Enriches AI-controlled player
         */
        @Test
        @DisplayName("UT-ASSEMBLER-03: Enriches AI-controlled player")
        void testEnrichAiControlledPlayer() {
            // GIVEN: A domain player
            Player player = TestDataBuilder.createPlayer("player3", "AIPlayer", PlayerColor.GREEN);

            // Mock PlayerContextService responses
            when(playerContextService.isAdmin("player3")).thenReturn(false);
            when(playerContextService.isConnected("player3")).thenReturn(true);
            when(playerContextService.isAiControlled("player3")).thenReturn(true);

            // WHEN: Enriching player with session state
            PlayerWithSessionState enriched = playerStateAssembler.toPlayerWithSessionState(player);

            // THEN: Enriched player has correct session state
            assertNotNull(enriched);
            assertEquals(player, enriched.getPlayer());
            assertFalse(enriched.isAdmin());
            assertTrue(enriched.isConnected());
            assertTrue(enriched.isAiControlled());
        }

        /**
         * UT-ASSEMBLER-04: Calls PlayerContextService with correct player ID
         */
        @Test
        @DisplayName("UT-ASSEMBLER-04: Calls PlayerContextService with correct player ID")
        void testCallsPlayerContextServiceWithCorrectId() {
            // GIVEN: A domain player
            Player player = TestDataBuilder.createPlayer("player4", "Player4", PlayerColor.YELLOW);

            when(playerContextService.isAdmin("player4")).thenReturn(false);
            when(playerContextService.isConnected("player4")).thenReturn(true);
            when(playerContextService.isAiControlled("player4")).thenReturn(false);

            // WHEN: Enriching player with session state
            playerStateAssembler.toPlayerWithSessionState(player);

            // THEN: PlayerContextService methods are called with correct player ID
            verify(playerContextService).isAdmin("player4");
            verify(playerContextService).isConnected("player4");
            verify(playerContextService).isAiControlled("player4");
        }
    }

    @Nested
    @DisplayName("Multiple Player Enrichment")
    class MultiplePlayerEnrichment {

        /**
         * UT-ASSEMBLER-05: Enriches list of players with session states
         */
        @Test
        @DisplayName("UT-ASSEMBLER-05: Enriches list of players")
        void testEnrichMultiplePlayers() {
            // GIVEN: A list of domain players
            Player player1 = TestDataBuilder.createPlayer("player1", "Player1", PlayerColor.RED);
            Player player2 = TestDataBuilder.createPlayer("player2", "Player2", PlayerColor.BLUE);
            Player player3 = TestDataBuilder.createPlayer("player3", "Player3", PlayerColor.GREEN);
            List<Player> players = List.of(player1, player2, player3);

            // Mock PlayerContextService responses
            when(playerContextService.isAdmin("player1")).thenReturn(true);
            when(playerContextService.isConnected("player1")).thenReturn(true);
            when(playerContextService.isAiControlled("player1")).thenReturn(false);

            when(playerContextService.isAdmin("player2")).thenReturn(false);
            when(playerContextService.isConnected("player2")).thenReturn(true);
            when(playerContextService.isAiControlled("player2")).thenReturn(false);

            when(playerContextService.isAdmin("player3")).thenReturn(false);
            when(playerContextService.isConnected("player3")).thenReturn(false);
            when(playerContextService.isAiControlled("player3")).thenReturn(true);

            // WHEN: Enriching players with session states
            List<PlayerWithSessionState> enriched = playerStateAssembler.toPlayerWithSessionStates(players);

            // THEN: All players are enriched correctly
            assertNotNull(enriched);
            assertEquals(3, enriched.size());

            // Verify first player (admin, connected, not AI)
            PlayerWithSessionState enrichedPlayer1 = enriched.get(0);
            assertEquals(player1, enrichedPlayer1.getPlayer());
            assertTrue(enrichedPlayer1.isAdmin());
            assertTrue(enrichedPlayer1.isConnected());
            assertFalse(enrichedPlayer1.isAiControlled());

            // Verify second player (not admin, connected, not AI)
            PlayerWithSessionState enrichedPlayer2 = enriched.get(1);
            assertEquals(player2, enrichedPlayer2.getPlayer());
            assertFalse(enrichedPlayer2.isAdmin());
            assertTrue(enrichedPlayer2.isConnected());
            assertFalse(enrichedPlayer2.isAiControlled());

            // Verify third player (not admin, not connected, AI)
            PlayerWithSessionState enrichedPlayer3 = enriched.get(2);
            assertEquals(player3, enrichedPlayer3.getPlayer());
            assertFalse(enrichedPlayer3.isAdmin());
            assertFalse(enrichedPlayer3.isConnected());
            assertTrue(enrichedPlayer3.isAiControlled());
        }

        /**
         * UT-ASSEMBLER-06: Returns empty list when given empty list
         */
        @Test
        @DisplayName("UT-ASSEMBLER-06: Handles empty player list")
        void testEnrichEmptyPlayerList() {
            // GIVEN: Empty list of players
            List<Player> players = List.of();

            // WHEN: Enriching empty list
            List<PlayerWithSessionState> enriched = playerStateAssembler.toPlayerWithSessionStates(players);

            // THEN: Returns empty list
            assertNotNull(enriched);
            assertTrue(enriched.isEmpty());
        }

        /**
         * Verifies that PlayerContextService is called for each player in list
         */
        @Test
        @DisplayName("Calls PlayerContextService for each player in list")
        void testCallsPlayerContextServiceForEachPlayer() {
            // GIVEN: A list of domain players
            Player player1 = TestDataBuilder.createPlayer("player1", "Player1", PlayerColor.RED);
            Player player2 = TestDataBuilder.createPlayer("player2", "Player2", PlayerColor.BLUE);
            List<Player> players = List.of(player1, player2);

            when(playerContextService.isAdmin(anyString())).thenReturn(false);
            when(playerContextService.isConnected(anyString())).thenReturn(true);
            when(playerContextService.isAiControlled(anyString())).thenReturn(false);

            // WHEN: Enriching players
            playerStateAssembler.toPlayerWithSessionStates(players);

            // THEN: PlayerContextService methods are called for each player
            verify(playerContextService, times(2)).isAdmin(anyString());
            verify(playerContextService, times(2)).isConnected(anyString());
            verify(playerContextService, times(2)).isAiControlled(anyString());

            // Verify specific player IDs
            verify(playerContextService).isAdmin("player1");
            verify(playerContextService).isAdmin("player2");
        }
    }

    @Nested
    @DisplayName("Edge Cases")
    class EdgeCases {

        /**
         * Verifies behavior with all states set to true
         */
        @Test
        @DisplayName("Handles player with all states true")
        void testPlayerWithAllStatesTrue() {
            // GIVEN: A domain player with all states true
            Player player = TestDataBuilder.createPlayer("player1", "Player1", PlayerColor.RED);

            when(playerContextService.isAdmin("player1")).thenReturn(true);
            when(playerContextService.isConnected("player1")).thenReturn(true);
            when(playerContextService.isAiControlled("player1")).thenReturn(true);

            // WHEN: Enriching player
            PlayerWithSessionState enriched = playerStateAssembler.toPlayerWithSessionState(player);

            // THEN: All states are true
            assertTrue(enriched.isAdmin());
            assertTrue(enriched.isConnected());
            assertTrue(enriched.isAiControlled());
        }

        /**
         * Verifies behavior with all states set to false
         */
        @Test
        @DisplayName("Handles player with all states false")
        void testPlayerWithAllStatesFalse() {
            // GIVEN: A domain player with all states false
            Player player = TestDataBuilder.createPlayer("player1", "Player1", PlayerColor.RED);

            when(playerContextService.isAdmin("player1")).thenReturn(false);
            when(playerContextService.isConnected("player1")).thenReturn(false);
            when(playerContextService.isAiControlled("player1")).thenReturn(false);

            // WHEN: Enriching player
            PlayerWithSessionState enriched = playerStateAssembler.toPlayerWithSessionState(player);

            // THEN: All states are false
            assertFalse(enriched.isAdmin());
            assertFalse(enriched.isConnected());
            assertFalse(enriched.isAiControlled());
        }
    }
}
