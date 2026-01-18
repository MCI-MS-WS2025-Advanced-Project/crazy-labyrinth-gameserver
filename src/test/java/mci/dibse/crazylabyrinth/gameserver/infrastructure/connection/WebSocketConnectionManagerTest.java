package mci.dibse.crazylabyrinth.gameserver.infrastructure.connection;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;

/**
 * Unit tests for WebSocketConnectionManager
 * Verifies correct connection management and message routing
 * Maps to test cases: UT-CONNECTION-MGR-01 through UT-CONNECTION-MGR-15
 */
@DisplayName("WebSocketConnectionManager Tests")
class WebSocketConnectionManagerTest {

    private WebSocketConnectionManager connectionManager;

    @BeforeEach
    void setUp() {
        connectionManager = new WebSocketConnectionManager();
    }

    @Nested
    @DisplayName("Session Management")
    class SessionManagement {

        /**
         * UT-CONNECTION-MGR-01: Adds and retrieves session
         */
        @Test
        @DisplayName("UT-CONNECTION-MGR-01: Adds session correctly")
        void testAddSession() throws IOException {
            // GIVEN: Mock WebSocket session
            WebSocketSession session = mock(WebSocketSession.class);
            when(session.getId()).thenReturn("session1");
            when(session.isOpen()).thenReturn(true);

            // WHEN: Adding session
            connectionManager.addSession(session);

            // THEN: Session can be retrieved via session ID
            connectionManager.sendToSessionById("session1", "test message");
            verify(session).sendMessage(any(TextMessage.class));
        }

        /**
         * UT-CONNECTION-MGR-02: Removes session correctly
         */
        @Test
        @DisplayName("UT-CONNECTION-MGR-02: Removes session correctly")
        void testRemoveSession() throws IOException {
            // GIVEN: Added session
            WebSocketSession session = mock(WebSocketSession.class);
            when(session.getId()).thenReturn("session1");
            when(session.isOpen()).thenReturn(true);
            connectionManager.addSession(session);

            // WHEN: Removing session
            connectionManager.removeSession("session1");

            // THEN: Session is no longer reachable
            connectionManager.sendToSessionById("session1", "test message");
            verify(session, never()).sendMessage(any(TextMessage.class));
        }

        /**
         * UT-CONNECTION-MGR-03: Registers player session mapping
         */
        @Test
        @DisplayName("UT-CONNECTION-MGR-03: Registers player session")
        void testRegisterPlayerSession() {
            // GIVEN: Player ID and session ID
            String playerId = "player1";
            String sessionId = "session1";

            // WHEN: Registering player session
            connectionManager.registerPlayerSession(playerId, sessionId);

            // THEN: Player can be retrieved from session ID
            assertEquals(playerId, connectionManager.getPlayerId(sessionId));
        }

        /**
         * UT-CONNECTION-MGR-04: Unregisters player session mapping
         */
        @Test
        @DisplayName("UT-CONNECTION-MGR-04: Unregisters player session")
        void testUnregisterPlayerSession() {
            // GIVEN: Registered player session
            String playerId = "player1";
            String sessionId = "session1";
            connectionManager.registerPlayerSession(playerId, sessionId);

            // WHEN: Unregistering player session
            connectionManager.unregisterPlayerSession(playerId);

            // THEN: Player cannot be retrieved
            assertNull(connectionManager.getPlayerId(sessionId));
        }
    }

    @Nested
    @DisplayName("Player-Session Association")
    class PlayerSessionAssociation {

        /**
         * UT-CONNECTION-MGR-05: Gets player ID from session ID
         */
        @Test
        @DisplayName("UT-CONNECTION-MGR-05: Retrieves player ID by session ID")
        void testGetPlayerId() {
            // GIVEN: Registered player session
            connectionManager.registerPlayerSession("player1", "session1");

            // WHEN: Getting player ID
            String playerId = connectionManager.getPlayerId("session1");

            // THEN: Returns correct player ID
            assertEquals("player1", playerId);
        }

        /**
         * UT-CONNECTION-MGR-06: Returns null for non-existent session
         */
        @Test
        @DisplayName("UT-CONNECTION-MGR-06: Returns null for unknown session")
        void testGetPlayerIdForUnknownSession() {
            // WHEN: Getting player ID for non-existent session
            String playerId = connectionManager.getPlayerId("unknown-session");

            // THEN: Returns null
            assertNull(playerId);
        }

        /**
         * UT-CONNECTION-MGR-07: Gets session by player ID
         */
        @Test
        @DisplayName("UT-CONNECTION-MGR-07: Retrieves session by player ID")
        void testGetSessionByPlayerId() throws IOException {
            // GIVEN: Session and registered player
            WebSocketSession session = mock(WebSocketSession.class);
            when(session.getId()).thenReturn("session1");
            when(session.isOpen()).thenReturn(true);
            connectionManager.addSession(session);
            connectionManager.registerPlayerSession("player1", "session1");

            // WHEN: Getting session by player ID
            WebSocketSession retrieved = connectionManager.getSessionByPlayerId("player1");

            // THEN: Returns correct session
            assertNotNull(retrieved);
            assertEquals("session1", retrieved.getId());
        }

        /**
         * UT-CONNECTION-MGR-08: Returns null for player without session
         */
        @Test
        @DisplayName("UT-CONNECTION-MGR-08: Returns null for player without session")
        void testGetSessionByPlayerIdForUnknownPlayer() {
            // WHEN: Getting session for non-existent player
            WebSocketSession session = connectionManager.getSessionByPlayerId("unknown-player");

            // THEN: Returns null
            assertNull(session);
        }
    }

    @Nested
    @DisplayName("Message Sending")
    class MessageSending {

        /**
         * UT-CONNECTION-MGR-09: Sends message to player
         */
        @Test
        @DisplayName("UT-CONNECTION-MGR-09: Sends message to player")
        void testSendToPlayer() throws IOException {
            // GIVEN: Session and registered player
            WebSocketSession session = mock(WebSocketSession.class);
            when(session.getId()).thenReturn("session1");
            when(session.isOpen()).thenReturn(true);
            connectionManager.addSession(session);
            connectionManager.registerPlayerSession("player1", "session1");

            // WHEN: Sending message to player
            connectionManager.sendToPlayer("player1", "test message");

            // THEN: Message is sent to session
            verify(session).sendMessage(any(TextMessage.class));
        }

        /**
         * UT-CONNECTION-MGR-10: Sends message to session by ID
         */
        @Test
        @DisplayName("UT-CONNECTION-MGR-10: Sends message to session by ID")
        void testSendToSessionById() throws IOException {
            // GIVEN: Session
            WebSocketSession session = mock(WebSocketSession.class);
            when(session.getId()).thenReturn("session1");
            when(session.isOpen()).thenReturn(true);
            connectionManager.addSession(session);

            // WHEN: Sending message to session by ID
            connectionManager.sendToSessionById("session1", "test message");

            // THEN: Message is sent to session
            verify(session).sendMessage(any(TextMessage.class));
        }

        /**
         * UT-CONNECTION-MGR-11: Broadcasts message to all authenticated players
         */
        @Test
        @DisplayName("UT-CONNECTION-MGR-11: Broadcasts to all players")
        void testBroadcast() throws IOException {
            // GIVEN: Multiple sessions and registered players
            WebSocketSession session1 = mock(WebSocketSession.class);
            when(session1.getId()).thenReturn("session1");
            when(session1.isOpen()).thenReturn(true);

            WebSocketSession session2 = mock(WebSocketSession.class);
            when(session2.getId()).thenReturn("session2");
            when(session2.isOpen()).thenReturn(true);

            connectionManager.addSession(session1);
            connectionManager.addSession(session2);
            connectionManager.registerPlayerSession("player1", "session1");
            connectionManager.registerPlayerSession("player2", "session2");

            // WHEN: Broadcasting message
            connectionManager.broadcast("broadcast message");

            // THEN: Message is sent to all registered players
            verify(session1, timeout(1000)).sendMessage(any(TextMessage.class));
            verify(session2, timeout(1000)).sendMessage(any(TextMessage.class));
        }

        /**
         * UT-CONNECTION-MGR-12: Does not send to closed session
         */
        @Test
        @DisplayName("UT-CONNECTION-MGR-12: Skips closed sessions")
        void testDoesNotSendToClosedSession() throws IOException {
            // GIVEN: Closed session
            WebSocketSession session = mock(WebSocketSession.class);
            when(session.getId()).thenReturn("session1");
            when(session.isOpen()).thenReturn(false);
            connectionManager.addSession(session);
            connectionManager.registerPlayerSession("player1", "session1");

            // WHEN: Sending message to player
            connectionManager.sendToPlayer("player1", "test message");

            // THEN: Message is not sent (session is closed)
            verify(session, never()).sendMessage(any(TextMessage.class));
        }
    }

    @Nested
    @DisplayName("Connection Closing")
    class ConnectionClosing {

        /**
         * UT-CONNECTION-MGR-13: Closes connection for player
         */
        @Test
        @DisplayName("UT-CONNECTION-MGR-13: Closes connection by player ID")
        void testCloseConnection() throws IOException {
            // GIVEN: Session and registered player
            WebSocketSession session = mock(WebSocketSession.class);
            when(session.getId()).thenReturn("session1");
            when(session.isOpen()).thenReturn(true);
            connectionManager.addSession(session);
            connectionManager.registerPlayerSession("player1", "session1");

            // WHEN: Closing connection for player
            connectionManager.closeConnection("player1", "Kicked");

            // THEN: Session is closed with reason
            verify(session).close(any(CloseStatus.class));
        }

        /**
         * UT-CONNECTION-MGR-14: Closes connection by session ID
         */
        @Test
        @DisplayName("UT-CONNECTION-MGR-14: Closes connection by session ID")
        void testCloseConnectionBySessionId() throws IOException {
            // GIVEN: Session
            WebSocketSession session = mock(WebSocketSession.class);
            when(session.getId()).thenReturn("session1");
            when(session.isOpen()).thenReturn(true);
            connectionManager.addSession(session);

            // WHEN: Closing connection by session ID
            connectionManager.closeConnectionBySessionId("session1", "Timeout");

            // THEN: Session is closed with reason
            verify(session).close(any(CloseStatus.class));
        }

        /**
         * UT-CONNECTION-MGR-15: Handles IOException when closing connection
         */
        @Test
        @DisplayName("UT-CONNECTION-MGR-15: Handles IOException gracefully")
        void testCloseConnectionHandlesIOException() throws IOException {
            // GIVEN: Session that throws IOException on close
            WebSocketSession session = mock(WebSocketSession.class);
            when(session.getId()).thenReturn("session1");
            when(session.isOpen()).thenReturn(true);
            doThrow(new IOException("Connection error")).when(session).close(any(CloseStatus.class));
            connectionManager.addSession(session);
            connectionManager.registerPlayerSession("player1", "session1");

            // WHEN: Closing connection
            assertDoesNotThrow(() -> connectionManager.closeConnection("player1", "Kicked"));

            // THEN: No exception is thrown (handled internally)
        }
    }

    @Nested
    @DisplayName("Edge Cases")
    class EdgeCases {

        /**
         * Verifies behavior when sending to non-existent player
         */
        @Test
        @DisplayName("Handles sending to non-existent player")
        void testSendToNonExistentPlayer() {
            // WHEN: Sending to non-existent player
            assertDoesNotThrow(() -> connectionManager.sendToPlayer("unknown-player", "message"));

            // THEN: No exception is thrown
        }

        /**
         * Verifies behavior when removing session also removes player mapping
         */
        @Test
        @DisplayName("Removing session removes player mapping")
        void testRemoveSessionRemovesPlayerMapping() {
            // GIVEN: Session and registered player
            connectionManager.registerPlayerSession("player1", "session1");

            // WHEN: Removing session
            connectionManager.removeSession("session1");

            // THEN: Player mapping is also removed
            assertNull(connectionManager.getPlayerId("session1"));
        }

        /**
         * Verifies broadcast doesn't send to unauthenticated sessions
         */
        @Test
        @DisplayName("Broadcast only sends to authenticated players")
        void testBroadcastOnlyToAuthenticatedPlayers() throws IOException {
            // GIVEN: Session without player registration
            WebSocketSession session = mock(WebSocketSession.class);
            when(session.getId()).thenReturn("session1");
            when(session.isOpen()).thenReturn(true);
            connectionManager.addSession(session);
            // NOT registering player session

            // WHEN: Broadcasting message
            connectionManager.broadcast("broadcast message");

            // THEN: Message is not sent to unauthenticated session
            verify(session, never()).sendMessage(any(TextMessage.class));
        }
    }
}
