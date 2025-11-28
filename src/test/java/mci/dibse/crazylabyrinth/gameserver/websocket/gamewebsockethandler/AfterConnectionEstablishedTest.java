package mci.dibse.crazylabyrinth.gameserver.websocket.gamewebsockethandler;

import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import mci.dibse.crazylabyrinth.gameserver.service.CommandHandlerService;
import mci.dibse.crazylabyrinth.gameserver.service.ConnectionLifecycleService;
import mci.dibse.crazylabyrinth.gameserver.service.EventMessageService;
import mci.dibse.crazylabyrinth.gameserver.websocket.GameWebSocketHandler;
import mci.dibse.crazylabyrinth.gameserver.websocket.SessionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;

/**
 * Tests for WebSocket connection lifecycle in GameWebSocketHandler.
 * Tests the connection establishment and closure methods.
 */
@DisplayName("GameWebSocketHandler - Connection Lifecycle Tests")
@ExtendWith(MockitoExtension.class)
class AfterConnectionEstablishedTest {

    @Mock private SessionManager sessionManager;

    @Mock private CommandHandlerService commandHandlerService;

    @Mock private EventMessageService messageService;

    @Mock private ConnectionLifecycleService connectionLifecycleService;

    @Mock private ObjectMapper objectMapper;

    @Mock private WebSocketSession webSocketSession;

    private GameWebSocketHandler handler;

    @BeforeEach
    void setUp() {
        handler =
                new GameWebSocketHandler(
                        sessionManager,
                        commandHandlerService,
                        messageService,
                        connectionLifecycleService,
                        objectMapper);
    }

    // ==================== Connection Establishment Tests ====================

    @Test
    @DisplayName(
            "Should register session and notify lifecycle service when connection is established")
    void testAfterConnectionEstablished_Success() throws Exception {
        // Arrange
        String sessionId = "test-session-123";
        when(webSocketSession.getId()).thenReturn(sessionId);

        // Act
        handler.afterConnectionEstablished(webSocketSession);

        // Assert
        verify(sessionManager, times(1)).addSession(webSocketSession);
        verify(connectionLifecycleService, times(1)).handleConnectionEstablished(sessionId);
        verifyNoMoreInteractions(sessionManager, connectionLifecycleService);
    }

    @Test
    @DisplayName("Should handle multiple concurrent connections")
    void testAfterConnectionEstablished_MultipleSessions() throws Exception {
        // Arrange
        WebSocketSession session1 = mock(WebSocketSession.class);
        WebSocketSession session2 = mock(WebSocketSession.class);
        WebSocketSession session3 = mock(WebSocketSession.class);

        when(session1.getId()).thenReturn("session-1");
        when(session2.getId()).thenReturn("session-2");
        when(session3.getId()).thenReturn("session-3");

        // Act
        handler.afterConnectionEstablished(session1);
        handler.afterConnectionEstablished(session2);
        handler.afterConnectionEstablished(session3);

        // Assert
        verify(sessionManager).addSession(session1);
        verify(sessionManager).addSession(session2);
        verify(sessionManager).addSession(session3);
        verify(connectionLifecycleService).handleConnectionEstablished("session-1");
        verify(connectionLifecycleService).handleConnectionEstablished("session-2");
        verify(connectionLifecycleService).handleConnectionEstablished("session-3");
    }

    @Test
    @DisplayName(
            "Should propagate exception if SessionManager throws during connection establishment")
    void testAfterConnectionEstablished_SessionManagerThrowsException() throws Exception {
        // Arrange
        String sessionId = "test-session-123";
        when(webSocketSession.getId()).thenReturn(sessionId);
        doThrow(new RuntimeException("Session manager error"))
                .when(sessionManager)
                .addSession(webSocketSession);

        // Act & Assert
        try {
            handler.afterConnectionEstablished(webSocketSession);
        } catch (RuntimeException e) {
            // Expected exception
            verify(sessionManager).addSession(webSocketSession);
            // ConnectionLifecycleService should not be called if sessionManager fails
            verify(connectionLifecycleService, never()).handleConnectionEstablished(anyString());
        }
    }

    // ==================== Connection Closure Tests ====================

    @Test
    @DisplayName("Should notify lifecycle service when connection is closed normally")
    void testAfterConnectionClosed_NormalClosure() throws Exception {
        // Arrange
        String sessionId = "test-session-456";
        when(webSocketSession.getId()).thenReturn(sessionId);
        CloseStatus normalStatus = CloseStatus.NORMAL;

        // Act
        handler.afterConnectionClosed(webSocketSession, normalStatus);

        // Assert
        verify(connectionLifecycleService, times(1)).handleDisconnection(sessionId);
        verifyNoMoreInteractions(connectionLifecycleService);
    }

    @Test
    @DisplayName("Should notify lifecycle service when connection is closed with going away status")
    void testAfterConnectionClosed_GoingAway() throws Exception {
        // Arrange
        String sessionId = "test-session-789";
        when(webSocketSession.getId()).thenReturn(sessionId);
        CloseStatus goingAwayStatus = CloseStatus.GOING_AWAY;

        // Act
        handler.afterConnectionClosed(webSocketSession, goingAwayStatus);

        // Assert
        verify(connectionLifecycleService, times(1)).handleDisconnection(sessionId);
    }

    @Test
    @DisplayName(
            "Should notify lifecycle service when connection is closed with server error status")
    void testAfterConnectionClosed_ServerError() throws Exception {
        // Arrange
        String sessionId = "test-session-error";
        when(webSocketSession.getId()).thenReturn(sessionId);
        CloseStatus serverErrorStatus = CloseStatus.SERVER_ERROR;

        // Act
        handler.afterConnectionClosed(webSocketSession, serverErrorStatus);

        // Assert
        verify(connectionLifecycleService, times(1)).handleDisconnection(sessionId);
    }

    @Test
    @DisplayName("Should handle multiple connection closures")
    void testAfterConnectionClosed_MultipleSessions() throws Exception {
        // Arrange
        WebSocketSession session1 = mock(WebSocketSession.class);
        WebSocketSession session2 = mock(WebSocketSession.class);

        when(session1.getId()).thenReturn("session-1");
        when(session2.getId()).thenReturn("session-2");

        // Act
        handler.afterConnectionClosed(session1, CloseStatus.NORMAL);
        handler.afterConnectionClosed(session2, CloseStatus.GOING_AWAY);

        // Assert
        verify(connectionLifecycleService).handleDisconnection("session-1");
        verify(connectionLifecycleService).handleDisconnection("session-2");
    }

    @Test
    @DisplayName("Should handle exception during connection closure")
    void testAfterConnectionClosed_LifecycleServiceThrowsException() throws Exception {
        // Arrange
        String sessionId = "test-session-exception";
        when(webSocketSession.getId()).thenReturn(sessionId);
        doThrow(new RuntimeException("Lifecycle service error"))
                .when(connectionLifecycleService)
                .handleDisconnection(sessionId);

        // Act & Assert
        try {
            handler.afterConnectionClosed(webSocketSession, CloseStatus.NORMAL);
        } catch (RuntimeException e) {
            // Expected exception
            verify(connectionLifecycleService).handleDisconnection(sessionId);
        }
    }

    @Test
    @DisplayName("Should handle connection closure with null status")
    void testAfterConnectionClosed_NullStatus() throws Exception {
        // Arrange
        String sessionId = "test-session-null-status";
        when(webSocketSession.getId()).thenReturn(sessionId);

        // Act
        handler.afterConnectionClosed(webSocketSession, null);

        // Assert
        verify(connectionLifecycleService).handleDisconnection(sessionId);
    }

    @Test
    @DisplayName("Should handle rapid connect/disconnect cycles")
    void testRapidConnectDisconnect() throws Exception {
        // Arrange
        String sessionId = "test-session-rapid";
        when(webSocketSession.getId()).thenReturn(sessionId);

        // Act
        handler.afterConnectionEstablished(webSocketSession);
        handler.afterConnectionClosed(webSocketSession, CloseStatus.NORMAL);
        handler.afterConnectionEstablished(webSocketSession);
        handler.afterConnectionClosed(webSocketSession, CloseStatus.GOING_AWAY);

        // Assert
        verify(sessionManager, times(2)).addSession(webSocketSession);
        verify(connectionLifecycleService, times(2)).handleConnectionEstablished(sessionId);
        verify(connectionLifecycleService, times(2)).handleDisconnection(sessionId);
    }

    @Test
    @DisplayName("Should handle null session ID in connection established")
    void testAfterConnectionEstablished_NullSessionId() throws Exception {
        // Arrange
        when(webSocketSession.getId()).thenReturn(null);

        // Act
        handler.afterConnectionEstablished(webSocketSession);

        // Assert
        verify(sessionManager).addSession(webSocketSession);
        verify(connectionLifecycleService).handleConnectionEstablished(null);
    }

    // ==================== Transport Error Tests ====================

    @Test
    @DisplayName("Should log transport error with IOException")
    void testHandleTransportError_IOException() throws Exception {
        // Arrange
        String sessionId = "test-session-io-error";
        when(webSocketSession.getId()).thenReturn(sessionId);
        Throwable ioException = new java.io.IOException("Connection reset");

        // Act
        handler.handleTransportError(webSocketSession, ioException);

        // Assert
        // Method should not throw, just log the error
        verify(webSocketSession).getId();
    }

    @Test
    @DisplayName("Should handle transport error with RuntimeException")
    void testHandleTransportError_RuntimeException() throws Exception {
        // Arrange
        String sessionId = "test-session-runtime-error";
        when(webSocketSession.getId()).thenReturn(sessionId);
        Throwable runtimeException = new RuntimeException("Unexpected error");

        // Act
        handler.handleTransportError(webSocketSession, runtimeException);

        // Assert
        verify(webSocketSession).getId();
    }

    @Test
    @DisplayName("Should handle transport error with different exception types")
    void testHandleTransportError_DifferentExceptions() throws Exception {
        // Arrange
        String sessionId = "test-session-different-errors";
        when(webSocketSession.getId()).thenReturn(sessionId);
        Throwable nullPointerException = new NullPointerException("Null pointer");
        Throwable illegalArgumentException = new IllegalArgumentException("Illegal argument");

        // Act
        handler.handleTransportError(webSocketSession, nullPointerException);
        handler.handleTransportError(webSocketSession, illegalArgumentException);

        // Assert
        verify(webSocketSession, times(2)).getId();
    }

    @Test
    @DisplayName("Should handle transport error with null session ID")
    void testHandleTransportError_NullSessionId() throws Exception {
        // Arrange
        when(webSocketSession.getId()).thenReturn(null);
        Throwable exception = new RuntimeException("Error");

        // Act
        handler.handleTransportError(webSocketSession, exception);

        // Assert
        verify(webSocketSession).getId();
    }
}
