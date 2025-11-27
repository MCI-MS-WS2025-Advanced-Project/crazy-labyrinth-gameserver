package mci.dibse.crazylabyrinth.gameserver.websocket.sessionmanager;

import mci.dibse.crazylabyrinth.gameserver.websocket.SessionManager;
import mci.dibse.crazylabyrinth.gameserver.websocket.SessionManagerImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests for SessionManager.broadcast() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SessionManager - Broadcast")
class BroadcastTest {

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
    @DisplayName("Should broadcast message to all sessions")
    void broadcast_MultipleSessions_ShouldSendToAll() throws Exception {
        // Arrange
        when(session1.getId()).thenReturn("session-1");
        when(session2.getId()).thenReturn("session-2");
        when(session3.getId()).thenReturn("session-3");
        when(session1.isOpen()).thenReturn(true);
        when(session2.isOpen()).thenReturn(true);
        when(session3.isOpen()).thenReturn(true);

        sessionManager.addSession(session1);
        sessionManager.addSession(session2);
        sessionManager.addSession(session3);

        String message = "test broadcast message";

        // Act
        sessionManager.broadcast(message);

        // Assert
        verify(session1).sendMessage(any(TextMessage.class));
        verify(session2).sendMessage(any(TextMessage.class));
        verify(session3).sendMessage(any(TextMessage.class));
    }

    @Test
    @DisplayName("Should not fail when no sessions exist")
    void broadcast_NoSessions_ShouldNotThrow() {
        // Act & Assert
        assertDoesNotThrow(() -> sessionManager.broadcast("test message"));
    }

    @Test
    @DisplayName("Should skip closed sessions when broadcasting")
    void broadcast_SomeClosedSessions_ShouldSkipClosed() throws Exception {
        // Arrange
        when(session1.getId()).thenReturn("session-1");
        when(session2.getId()).thenReturn("session-2");
        when(session3.getId()).thenReturn("session-3");
        when(session1.isOpen()).thenReturn(true);
        when(session2.isOpen()).thenReturn(false); // closed session
        when(session3.isOpen()).thenReturn(true);

        sessionManager.addSession(session1);
        sessionManager.addSession(session2);
        sessionManager.addSession(session3);

        String message = "test message";

        // Act
        sessionManager.broadcast(message);

        // Assert
        verify(session1).sendMessage(any(TextMessage.class));
        verify(session2, never()).sendMessage(any(TextMessage.class));
        verify(session3).sendMessage(any(TextMessage.class));
    }

    @Test
    @DisplayName("Should handle exception from individual session")
    void broadcast_SessionThrowsException_ShouldContinueToOthers() throws Exception {
        // Arrange
        when(session1.getId()).thenReturn("session-1");
        when(session2.getId()).thenReturn("session-2");
        when(session3.getId()).thenReturn("session-3");
        when(session1.isOpen()).thenReturn(true);
        when(session2.isOpen()).thenReturn(true);
        when(session3.isOpen()).thenReturn(true);

        sessionManager.addSession(session1);
        sessionManager.addSession(session2);
        sessionManager.addSession(session3);

        doThrow(new IOException("Send failed")).when(session2).sendMessage(any(TextMessage.class));

        String message = "test message";

        // Act
        sessionManager.broadcast(message);

        // Assert
        verify(session1).sendMessage(any(TextMessage.class));
        verify(session2).sendMessage(any(TextMessage.class));
        verify(session3).sendMessage(any(TextMessage.class));
    }

    @Test
    @DisplayName("Should throw NullPointerException for null message")
    void broadcast_NullMessage_ShouldThrowNPE() {
        // Arrange
        when(session1.getId()).thenReturn("session-1");
        when(session1.isOpen()).thenReturn(true);
        sessionManager.addSession(session1);

        // Act & Assert - TextMessage doesn't accept null
        assertThrows(NullPointerException.class, () -> sessionManager.broadcast(null));
    }

    @Test
    @DisplayName("Should handle empty message")
    void broadcast_EmptyMessage_ShouldSendEmptyMessage() throws Exception {
        // Arrange
        when(session1.getId()).thenReturn("session-1");
        when(session1.isOpen()).thenReturn(true);
        sessionManager.addSession(session1);

        // Act
        sessionManager.broadcast("");

        // Assert
        verify(session1).sendMessage(any(TextMessage.class));
    }

    @Test
    @DisplayName("Should broadcast to single session")
    void broadcast_SingleSession_ShouldSend() throws Exception {
        // Arrange
        when(session1.getId()).thenReturn("session-1");
        when(session1.isOpen()).thenReturn(true);
        sessionManager.addSession(session1);

        String message = "test message";

        // Act
        sessionManager.broadcast(message);

        // Assert
        verify(session1).sendMessage(any(TextMessage.class));
    }
}

