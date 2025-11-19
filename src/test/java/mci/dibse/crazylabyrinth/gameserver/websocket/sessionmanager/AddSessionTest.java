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
 * Tests for SessionManager.addSession() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SessionManager - Add Session")
class AddSessionTest {

    @Mock
    private WebSocketSession session1;

    @Mock
    private WebSocketSession session2;

    @Mock
    private WebSocketSession session3;

    private SessionManager sessionManager;

    @BeforeEach
    void setUp() {
        sessionManager = new SessionManagerImpl();
    }

    @Test
    @DisplayName("Should add session successfully")
    void addSession_ValidSession_ShouldAddSuccessfully() {
        // Arrange
        when(session1.getId()).thenReturn("session-1");

        // Act
        sessionManager.addSession(session1);

        // Assert
        assertEquals(1, sessionManager.getSessionCount());
        assertNotNull(sessionManager.getSession("session-1"));
        assertEquals(session1, sessionManager.getSession("session-1"));
    }

    @Test
    @DisplayName("Should add multiple sessions")
    void addSession_MultipleSessions_ShouldAddAll() {
        // Arrange
        when(session1.getId()).thenReturn("session-1");
        when(session2.getId()).thenReturn("session-2");
        when(session3.getId()).thenReturn("session-3");

        // Act
        sessionManager.addSession(session1);
        sessionManager.addSession(session2);
        sessionManager.addSession(session3);

        // Assert
        assertEquals(3, sessionManager.getSessionCount());
        assertEquals(session1, sessionManager.getSession("session-1"));
        assertEquals(session2, sessionManager.getSession("session-2"));
        assertEquals(session3, sessionManager.getSession("session-3"));
    }

    @Test
    @DisplayName("Should replace existing session with same ID")
    void addSession_DuplicateSessionId_ShouldReplace() {
        // Arrange
        WebSocketSession oldSession = mock(WebSocketSession.class);
        WebSocketSession newSession = mock(WebSocketSession.class);
        when(oldSession.getId()).thenReturn("session-1");
        when(newSession.getId()).thenReturn("session-1");

        // Act
        sessionManager.addSession(oldSession);
        sessionManager.addSession(newSession);

        // Assert
        assertEquals(1, sessionManager.getSessionCount());
        assertEquals(newSession, sessionManager.getSession("session-1"));
        assertNotEquals(oldSession, sessionManager.getSession("session-1"));
    }

    @Test
    @DisplayName("Should throw NullPointerException for null session")
    void addSession_NullSession_ShouldThrowNPE() {
        // Act & Assert - implementation doesn't handle null
        assertThrows(NullPointerException.class, () -> sessionManager.addSession(null));
        assertEquals(0, sessionManager.getSessionCount());
    }

    @Test
    @DisplayName("Should increment session count correctly")
    void addSession_MultipleAdds_ShouldIncrementCount() {
        // Arrange
        when(session1.getId()).thenReturn("session-1");
        when(session2.getId()).thenReturn("session-2");

        // Act & Assert
        assertEquals(0, sessionManager.getSessionCount());

        sessionManager.addSession(session1);
        assertEquals(1, sessionManager.getSessionCount());

        sessionManager.addSession(session2);
        assertEquals(2, sessionManager.getSessionCount());
    }

    @Test
    @DisplayName("Should store session with correct ID")
    void addSession_ValidSession_ShouldStoreWithCorrectId() {
        // Arrange
        String sessionId = "test-session-123";
        when(session1.getId()).thenReturn(sessionId);

        // Act
        sessionManager.addSession(session1);

        // Assert
        WebSocketSession retrieved = sessionManager.getSession(sessionId);
        assertNotNull(retrieved);
        assertEquals(sessionId, retrieved.getId());
    }
}

