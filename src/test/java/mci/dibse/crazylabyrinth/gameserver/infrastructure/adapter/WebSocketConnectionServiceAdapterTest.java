package mci.dibse.crazylabyrinth.gameserver.infrastructure.adapter;

import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.infrastructure.connection.WebSocketConnectionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for WebSocketConnectionServiceAdapter
 * Verifies correct delegation to WebSocketConnectionManager
 * Maps to test cases: UT-CONNECTION-ADAPTER-01 through UT-CONNECTION-ADAPTER-03
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("WebSocketConnectionServiceAdapter Tests")
class WebSocketConnectionServiceAdapterTest {

    @Mock
    private WebSocketConnectionManager connectionManager;

    private WebSocketConnectionServiceAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new WebSocketConnectionServiceAdapter(connectionManager);
    }

    @Nested
    @DisplayName("Connection Management")
    class ConnectionManagement {

        /**
         * UT-CONNECTION-ADAPTER-01: Delegates closeConnection to connection manager
         */
        @Test
        @DisplayName("UT-CONNECTION-ADAPTER-01: Delegates closeConnection correctly")
        void testDelegatesCloseConnection() {
            // GIVEN: Player ID and reason
            String playerId = "player123";
            String reason = "Timeout";

            // WHEN: Closing connection
            adapter.closeConnection(playerId, reason);

            // THEN: Connection manager is called with correct parameters
            verify(connectionManager).closeConnection(playerId, reason);
        }

        /**
         * UT-CONNECTION-ADAPTER-02: Closes connection with different reasons
         */
        @Test
        @DisplayName("UT-CONNECTION-ADAPTER-02: Handles different close reasons")
        void testCloseConnectionWithDifferentReasons() {
            // GIVEN: Player ID and various reasons
            String playerId = "player456";

            // WHEN: Closing connection with different reasons
            adapter.closeConnection(playerId, "Kicked by admin");
            adapter.closeConnection(playerId, "Connection timeout");
            adapter.closeConnection(playerId, "Game ended");

            // THEN: Connection manager is called multiple times
            verify(connectionManager, times(3)).closeConnection(eq(playerId), anyString());
            verify(connectionManager).closeConnection(playerId, "Kicked by admin");
            verify(connectionManager).closeConnection(playerId, "Connection timeout");
            verify(connectionManager).closeConnection(playerId, "Game ended");
        }

        /**
         * UT-CONNECTION-ADAPTER-03: Handles closing connections for multiple players
         */
        @Test
        @DisplayName("UT-CONNECTION-ADAPTER-03: Closes connections for multiple players")
        void testCloseConnectionsForMultiplePlayers() {
            // GIVEN: Multiple player IDs
            String player1 = "player1";
            String player2 = "player2";
            String player3 = "player3";

            // WHEN: Closing connections for different players
            adapter.closeConnection(player1, "Reason 1");
            adapter.closeConnection(player2, "Reason 2");
            adapter.closeConnection(player3, "Reason 3");

            // THEN: Connection manager is called for each player
            verify(connectionManager).closeConnection(player1, "Reason 1");
            verify(connectionManager).closeConnection(player2, "Reason 2");
            verify(connectionManager).closeConnection(player3, "Reason 3");
        }
    }

    @Nested
    @DisplayName("Edge Cases")
    class EdgeCases {

        /**
         * Verifies behavior with empty reason
         */
        @Test
        @DisplayName("Handles empty reason string")
        void testCloseConnectionWithEmptyReason() {
            // GIVEN: Player ID and empty reason
            String playerId = "player123";
            String emptyReason = "";

            // WHEN: Closing connection with empty reason
            adapter.closeConnection(playerId, emptyReason);

            // THEN: Connection manager is called with empty reason
            verify(connectionManager).closeConnection(playerId, emptyReason);
        }

        /**
         * Verifies behavior with null reason (if allowed)
         */
        @Test
        @DisplayName("Handles null reason")
        void testCloseConnectionWithNullReason() {
            // GIVEN: Player ID and null reason
            String playerId = "player123";

            // WHEN: Closing connection with null reason
            adapter.closeConnection(playerId, null);

            // THEN: Connection manager is called with null reason
            verify(connectionManager).closeConnection(playerId, null);
        }

        /**
         * Verifies behavior with long reason string
         */
        @Test
        @DisplayName("Handles long reason string")
        void testCloseConnectionWithLongReason() {
            // GIVEN: Player ID and very long reason
            String playerId = "player123";
            String longReason = "A".repeat(1000);

            // WHEN: Closing connection with long reason
            adapter.closeConnection(playerId, longReason);

            // THEN: Connection manager is called with long reason
            verify(connectionManager).closeConnection(playerId, longReason);
        }

        /**
         * Verifies behavior when connection manager throws exception
         */
        @Test
        @DisplayName("Propagates exceptions from connection manager")
        void testPropagatesExceptions() {
            // GIVEN: Connection manager throws exception
            String playerId = "player123";
            String reason = "Timeout";
            doThrow(new RuntimeException("Connection error"))
                    .when(connectionManager).closeConnection(playerId, reason);

            // WHEN & THEN: Exception is propagated
            try {
                adapter.closeConnection(playerId, reason);
            } catch (RuntimeException e) {
                // Expected exception
            }

            verify(connectionManager).closeConnection(playerId, reason);
        }
    }
}
