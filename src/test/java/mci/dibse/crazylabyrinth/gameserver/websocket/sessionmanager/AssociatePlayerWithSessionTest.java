package mci.dibse.crazylabyrinth.gameserver.websocket.sessionmanager;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.websocket.SessionManager;
import mci.dibse.crazylabyrinth.gameserver.websocket.SessionManagerImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.socket.WebSocketSession;

/**
 * Tests for SessionManager.associatePlayerWithSession() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SessionManager - Associate Player With Session")
class AssociatePlayerWithSessionTest {

    @Mock private WebSocketSession session1;

    @Mock private WebSocketSession session2;

    private SessionManager sessionManager;

    @BeforeEach
    void setUp() {
        sessionManager = new SessionManagerImpl();
    }

    @Test
    @DisplayName("Should associate player with session successfully")
    void associatePlayerWithSession_ValidPlayerAndSession_ShouldAssociate() {
        // Arrange
        when(session1.getId()).thenReturn("session-1");
        sessionManager.addSession(session1);

        // Act
        sessionManager.associatePlayerWithSession("player-1", "session-1");

        // Assert
        assertEquals(session1, sessionManager.getSessionByPlayerId("player-1"));
        assertEquals("player-1", sessionManager.getPlayerIdBySessionId("session-1"));
    }

    @Test
    @DisplayName("Should handle multiple player associations")
    void associatePlayerWithSession_MultiplePlayers_ShouldAssociateAll() {
        // Arrange
        when(session1.getId()).thenReturn("session-1");
        when(session2.getId()).thenReturn("session-2");
        sessionManager.addSession(session1);
        sessionManager.addSession(session2);

        // Act
        sessionManager.associatePlayerWithSession("player-1", "session-1");
        sessionManager.associatePlayerWithSession("player-2", "session-2");

        // Assert
        assertEquals(session1, sessionManager.getSessionByPlayerId("player-1"));
        assertEquals(session2, sessionManager.getSessionByPlayerId("player-2"));
        assertEquals("player-1", sessionManager.getPlayerIdBySessionId("session-1"));
        assertEquals("player-2", sessionManager.getPlayerIdBySessionId("session-2"));
    }

    @Test
    @DisplayName("Should reassociate player to new session")
    void associatePlayerWithSession_PlayerReassociation_ShouldUpdateAssociation() {
        // Arrange
        when(session1.getId()).thenReturn("session-1");
        when(session2.getId()).thenReturn("session-2");
        sessionManager.addSession(session1);
        sessionManager.addSession(session2);
        sessionManager.associatePlayerWithSession("player-1", "session-1");

        // Act
        sessionManager.associatePlayerWithSession("player-1", "session-2");

        // Assert
        assertEquals(session2, sessionManager.getSessionByPlayerId("player-1"));
        assertNull(sessionManager.getPlayerIdBySessionId("session-1"));
        assertEquals("player-1", sessionManager.getPlayerIdBySessionId("session-2"));
    }

    @Test
    @DisplayName("Should handle associating player to non-existent session")
    void associatePlayerWithSession_NonExistentSession_ShouldStillAssociate() {
        // Act
        sessionManager.associatePlayerWithSession("player-1", "non-existent-session");

        // Assert
        assertEquals("player-1", sessionManager.getPlayerIdBySessionId("non-existent-session"));
    }

    @Test
    @DisplayName("Should throw NullPointerException for null player ID")
    void associatePlayerWithSession_NullPlayerId_ShouldThrowNPE() {
        // Arrange
        when(session1.getId()).thenReturn("session-1");
        sessionManager.addSession(session1);

        // Act & Assert - ConcurrentHashMap doesn't accept null keys
        assertThrows(
                NullPointerException.class,
                () -> sessionManager.associatePlayerWithSession(null, "session-1"));
    }

    @Test
    @DisplayName("Should throw NullPointerException for null session ID")
    void associatePlayerWithSession_NullSessionId_ShouldThrowNPE() {
        // Act & Assert - ConcurrentHashMap doesn't accept null values
        assertThrows(
                NullPointerException.class,
                () -> sessionManager.associatePlayerWithSession("player-1", null));
    }

    @Test
    @DisplayName("Should handle empty player ID")
    void associatePlayerWithSession_EmptyPlayerId_ShouldAssociate() {
        // Arrange
        when(session1.getId()).thenReturn("session-1");
        sessionManager.addSession(session1);

        // Act
        sessionManager.associatePlayerWithSession("", "session-1");

        // Assert
        assertEquals("", sessionManager.getPlayerIdBySessionId("session-1"));
    }

    @Test
    @DisplayName("Should allow multiple players to map to same session")
    void associatePlayerWithSession_MultiplePlayersOneSession_ShouldAllowMultiple() {
        // Arrange
        when(session1.getId()).thenReturn("session-1");
        sessionManager.addSession(session1);
        sessionManager.associatePlayerWithSession("player-1", "session-1");

        // Act
        sessionManager.associatePlayerWithSession("player-2", "session-1");

        // Assert - both players can map to same session
        assertEquals("player-2", sessionManager.getPlayerIdBySessionId("session-1"));
        assertEquals(session1, sessionManager.getSessionByPlayerId("player-1"));
        assertEquals(session1, sessionManager.getSessionByPlayerId("player-2"));
    }
}
