package mci.dibse.crazylabyrinth.gameserver.infrastructure.connection;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerContextService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for ConnectionTimeoutService
 * Verifies correct timeout management for authentication and reconnection
 * Maps to test cases: UT-TIMEOUT-SERVICE-01 through UT-TIMEOUT-SERVICE-10
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ConnectionTimeoutService Tests")
class ConnectionTimeoutServiceTest {

    @Mock
    private WebSocketConnectionManager connectionManager;

    @Mock
    private PlayerContextService playerContextService;

    private ConnectionTimeoutService timeoutService;
    private final long authTimeoutSeconds = 2; // Short timeout for testing
    private final long reconnectTimeoutSeconds = 2; // Short timeout for testing

    @BeforeEach
    void setUp() {
        timeoutService = new ConnectionTimeoutService(
                connectionManager,
                playerContextService,
                authTimeoutSeconds,
                reconnectTimeoutSeconds
        );
    }

    @AfterEach
    void tearDown() {
        timeoutService.shutdown();
    }

    @Nested
    @DisplayName("Authentication Timeout Management")
    class AuthenticationTimeoutManagement {

        /**
         * UT-TIMEOUT-SERVICE-01: Starts authentication timeout
         */
        @Test
        @DisplayName("UT-TIMEOUT-SERVICE-01: Starts auth timeout")
        void testStartAuthTimeout() {
            // WHEN: Starting auth timeout
            assertDoesNotThrow(() -> timeoutService.startAuthTimeout("session1"));

            // THEN: No exception is thrown
        }

        /**
         * UT-TIMEOUT-SERVICE-02: Cancels authentication timeout
         */
        @Test
        @DisplayName("UT-TIMEOUT-SERVICE-02: Cancels auth timeout")
        void testCancelAuthTimeout() {
            // GIVEN: Started auth timeout
            timeoutService.startAuthTimeout("session1");

            // WHEN: Cancelling auth timeout
            assertDoesNotThrow(() -> timeoutService.cancelAuthTimeout("session1"));

            // THEN: No exception is thrown
        }

        /**
         * UT-TIMEOUT-SERVICE-03: Cancel auth timeout is safe when not started
         */
        @Test
        @DisplayName("UT-TIMEOUT-SERVICE-03: Cancel non-existent auth timeout is safe")
        void testCancelNonExistentAuthTimeout() {
            // WHEN: Cancelling non-existent timeout
            assertDoesNotThrow(() -> timeoutService.cancelAuthTimeout("unknown-session"));

            // THEN: No exception is thrown
        }

        /**
         * UT-TIMEOUT-SERVICE-04: Auth timeout expires and closes connection
         */
        @Test
        @DisplayName("UT-TIMEOUT-SERVICE-04: Auth timeout closes unauthenticated connection")
        void testAuthTimeoutExpiresAndClosesConnection() throws InterruptedException {
            // GIVEN: Unauthenticated session
            String sessionId = "session1";
            when(connectionManager.getPlayerId(sessionId)).thenReturn(null);

            // WHEN: Starting auth timeout
            timeoutService.startAuthTimeout(sessionId);

            // Wait for timeout to expire
            Thread.sleep((authTimeoutSeconds + 1) * 1000);

            // THEN: Connection is closed
            verify(connectionManager, timeout(1000)).closeConnectionBySessionId(
                    eq(sessionId), anyString());
        }

        /**
         * UT-TIMEOUT-SERVICE-05: Auth timeout does not close authenticated session
         */
        @Test
        @DisplayName("UT-TIMEOUT-SERVICE-05: Auth timeout skips authenticated session")
        void testAuthTimeoutSkipsAuthenticatedSession() throws InterruptedException {
            // GIVEN: Authenticated session
            String sessionId = "session1";
            when(connectionManager.getPlayerId(sessionId)).thenReturn("player1");

            // WHEN: Starting auth timeout
            timeoutService.startAuthTimeout(sessionId);

            // Wait for timeout to expire
            Thread.sleep((authTimeoutSeconds + 1) * 1000);

            // THEN: Connection is NOT closed
            verify(connectionManager, never()).closeConnectionBySessionId(eq(sessionId), anyString());
        }

        /**
         * Verifies cleanup removes auth timeout
         */
        @Test
        @DisplayName("Cleanup removes auth timeout")
        void testCleanupSession() {
            // GIVEN: Started auth timeout
            timeoutService.startAuthTimeout("session1");

            // WHEN: Cleaning up session
            timeoutService.cleanupSession("session1");

            // THEN: No exception is thrown
            assertDoesNotThrow(() -> timeoutService.cleanupSession("session1"));
        }
    }

    @Nested
    @DisplayName("Reconnection Timeout Management")
    class ReconnectionTimeoutManagement {

        /**
         * UT-TIMEOUT-SERVICE-06: Starts reconnection timeout
         */
        @Test
        @DisplayName("UT-TIMEOUT-SERVICE-06: Starts reconnect timeout")
        void testStartReconnectTimeout() {
            // WHEN: Starting reconnect timeout
            assertDoesNotThrow(() -> timeoutService.startReconnectTimeout("player1"));

            // THEN: No exception is thrown
        }

        /**
         * UT-TIMEOUT-SERVICE-07: Cancels reconnection timeout
         */
        @Test
        @DisplayName("UT-TIMEOUT-SERVICE-07: Cancels reconnect timeout")
        void testCancelReconnectTimeout() {
            // GIVEN: Started reconnect timeout
            timeoutService.startReconnectTimeout("player1");

            // WHEN: Cancelling reconnect timeout
            assertDoesNotThrow(() -> timeoutService.cancelReconnectTimeout("player1"));

            // THEN: No exception is thrown
        }

        /**
         * UT-TIMEOUT-SERVICE-08: Cancel reconnect timeout is safe when not started
         */
        @Test
        @DisplayName("UT-TIMEOUT-SERVICE-08: Cancel non-existent reconnect timeout is safe")
        void testCancelNonExistentReconnectTimeout() {
            // WHEN: Cancelling non-existent timeout
            assertDoesNotThrow(() -> timeoutService.cancelReconnectTimeout("unknown-player"));

            // THEN: No exception is thrown
        }

        /**
         * UT-TIMEOUT-SERVICE-09: Reconnect timeout expires and invalidates token
         */
        @Test
        @DisplayName("UT-TIMEOUT-SERVICE-09: Reconnect timeout invalidates token")
        void testReconnectTimeoutExpiresAndInvalidatesToken() throws InterruptedException {
            // GIVEN: Disconnected player
            String playerId = "player1";
            when(playerContextService.isConnected(playerId)).thenReturn(false);

            // WHEN: Starting reconnect timeout
            timeoutService.startReconnectTimeout(playerId);

            // Wait for timeout to expire
            Thread.sleep((reconnectTimeoutSeconds + 1) * 1000);

            // THEN: Token is invalidated
            verify(playerContextService, timeout(1000)).invalidateTokenForPlayer(playerId);
        }

        /**
         * UT-TIMEOUT-SERVICE-10: Reconnect timeout does not invalidate reconnected player
         */
        @Test
        @DisplayName("UT-TIMEOUT-SERVICE-10: Reconnect timeout skips reconnected player")
        void testReconnectTimeoutSkipsReconnectedPlayer() throws InterruptedException {
            // GIVEN: Reconnected player
            String playerId = "player1";
            when(playerContextService.isConnected(playerId)).thenReturn(true);

            // WHEN: Starting reconnect timeout
            timeoutService.startReconnectTimeout(playerId);

            // Wait for timeout to expire
            Thread.sleep((reconnectTimeoutSeconds + 1) * 1000);

            // THEN: Token is NOT invalidated
            verify(playerContextService, never()).invalidateTokenForPlayer(playerId);
        }
    }

    @Nested
    @DisplayName("Timeout Clearing")
    class TimeoutClearing {

        /**
         * Clears all timeouts
         */
        @Test
        @DisplayName("Clears all timeouts")
        void testClearAllTimeouts() {
            // GIVEN: Started timeouts
            timeoutService.startAuthTimeout("session1");
            timeoutService.startReconnectTimeout("player1");

            // WHEN: Clearing all timeouts
            timeoutService.clearAllTimeouts();

            // THEN: No exception is thrown
            assertDoesNotThrow(() -> timeoutService.clearAllTimeouts());
        }
    }

    @Nested
    @DisplayName("Configuration")
    class Configuration {

        /**
         * Returns configured auth timeout
         */
        @Test
        @DisplayName("Returns configured auth timeout")
        void testGetAuthTimeoutSeconds() {
            // WHEN: Getting auth timeout
            long timeout = timeoutService.getAuthTimeoutSeconds();

            // THEN: Returns configured value
            assertEquals(authTimeoutSeconds, timeout);
        }

        /**
         * Returns configured reconnect timeout
         */
        @Test
        @DisplayName("Returns configured reconnect timeout")
        void testGetReconnectTimeoutSeconds() {
            // WHEN: Getting reconnect timeout
            long timeout = timeoutService.getReconnectTimeoutSeconds();

            // THEN: Returns configured value
            assertEquals(reconnectTimeoutSeconds, timeout);
        }
    }

    @Nested
    @DisplayName("Lifecycle")
    class Lifecycle {

        /**
         * Verifies shutdown completes without errors
         */
        @Test
        @DisplayName("Shutdown completes gracefully")
        void testShutdown() {
            // WHEN: Shutting down
            assertDoesNotThrow(() -> timeoutService.shutdown());

            // THEN: No exception is thrown
        }
    }
}
