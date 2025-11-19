package mci.dibse.crazylabyrinth.gameserver.websocket.sessionmanager;

import mci.dibse.crazylabyrinth.gameserver.websocket.SessionManager;
import mci.dibse.crazylabyrinth.gameserver.websocket.SessionManagerImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.socket.WebSocketSession;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests for SessionManager.removeSession() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SessionManager - Remove Session")
class RemoveSessionTest {

    @Mock
    private WebSocketSession session1;

    @Mock
    private WebSocketSession session2;

    private SessionManager sessionManager;

    @BeforeEach
    void setUp() {
        sessionManager = new SessionManagerImpl();
    }

    @Test
    @DisplayName("Should remove session successfully")
    void removeSession_ExistingSession_ShouldRemove() {
        // Arrange
        when(session1.getId()).thenReturn("session-1");
        sessionManager.addSession(session1);
        assertEquals(1, sessionManager.getSessionCount());

        // Act
        sessionManager.removeSession("session-1");

        // Assert
        assertEquals(0, sessionManager.getSessionCount());
        assertNull(sessionManager.getSession("session-1"));
    }

    @Test
    @DisplayName("Should handle removing non-existent session")
    void removeSession_NonExistentSession_ShouldNotThrow() {
        // Act & Assert
        assertDoesNotThrow(() -> sessionManager.removeSession("non-existent"));
        assertEquals(0, sessionManager.getSessionCount());
    }

    @Test
    @DisplayName("Should remove only specified session")
    void removeSession_MultipleSessionsRemoveOne_ShouldRemoveOnlyOne() {
        // Arrange
        when(session1.getId()).thenReturn("session-1");
        when(session2.getId()).thenReturn("session-2");
        sessionManager.addSession(session1);
        sessionManager.addSession(session2);
        assertEquals(2, sessionManager.getSessionCount());

        // Act
        sessionManager.removeSession("session-1");

        // Assert
        assertEquals(1, sessionManager.getSessionCount());
        assertNull(sessionManager.getSession("session-1"));
        assertNotNull(sessionManager.getSession("session-2"));
    }

    @Test
    @DisplayName("Should remove player association when removing session")
    void removeSession_SessionWithPlayer_ShouldRemovePlayerAssociation() {
        // Arrange
        when(session1.getId()).thenReturn("session-1");
        sessionManager.addSession(session1);
        sessionManager.associatePlayerWithSession("player-1", "session-1");
        assertNotNull(sessionManager.getSessionByPlayerId("player-1"));

        // Act
        sessionManager.removeSession("session-1");

        // Assert
        assertNull(sessionManager.getSession("session-1"));
        assertNull(sessionManager.getSessionByPlayerId("player-1"));
        assertNull(sessionManager.getPlayerIdBySessionId("session-1"));
    }

    @Test
    @DisplayName("Should throw NullPointerException for null session ID")
    void removeSession_NullSessionId_ShouldThrowNPE() {
        // Arrange
        when(session1.getId()).thenReturn("session-1");
        sessionManager.addSession(session1);

        // Act & Assert - ConcurrentHashMap doesn't accept null keys
        assertThrows(NullPointerException.class, () -> sessionManager.removeSession(null));
        assertEquals(1, sessionManager.getSessionCount());
    }

    @Test
    @DisplayName("Should decrement session count correctly")
    void removeSession_MultipleRemoves_ShouldDecrementCount() {
        // Arrange
        WebSocketSession session3 = mock(WebSocketSession.class);
        when(session1.getId()).thenReturn("session-1");
        when(session2.getId()).thenReturn("session-2");
        when(session3.getId()).thenReturn("session-3");
        sessionManager.addSession(session1);
        sessionManager.addSession(session2);
        sessionManager.addSession(session3);
        assertEquals(3, sessionManager.getSessionCount());

        // Act & Assert
        sessionManager.removeSession("session-1");
        assertEquals(2, sessionManager.getSessionCount());

        sessionManager.removeSession("session-2");
        assertEquals(1, sessionManager.getSessionCount());

        sessionManager.removeSession("session-3");
        assertEquals(0, sessionManager.getSessionCount());
    }

    @Test
    @DisplayName("Should be idempotent when removing same session multiple times")
    void removeSession_SameSessionMultipleTimes_ShouldBeIdempotent() {
        // Arrange
        when(session1.getId()).thenReturn("session-1");
        sessionManager.addSession(session1);

        // Act
        sessionManager.removeSession("session-1");
        sessionManager.removeSession("session-1");
        sessionManager.removeSession("session-1");

        // Assert
        assertEquals(0, sessionManager.getSessionCount());
        assertNull(sessionManager.getSession("session-1"));
    }
}

