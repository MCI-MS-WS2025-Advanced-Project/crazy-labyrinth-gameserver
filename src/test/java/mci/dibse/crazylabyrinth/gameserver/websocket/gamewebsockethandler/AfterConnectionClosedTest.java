package mci.dibse.crazylabyrinth.gameserver.websocket.gamewebsockethandler;

import static org.junit.jupiter.api.Assertions.*;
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
 * Tests for WebSocket connection closure in GameWebSocketHandler.
 * Tests the afterConnectionClosed method with various scenarios.
 */
@DisplayName("GameWebSocketHandler - After Connection Closed")
@ExtendWith(MockitoExtension.class)
class AfterConnectionClosedTest {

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

    // ==================== Normal Closure Tests ====================

    @Test
    @DisplayName(
            "Should remove session and notify lifecycle service when connection closes normally")
    void afterConnectionClosed_NormalClosure_ShouldCleanup() throws Exception {
        // Arrange
        String sessionId = "test-session-123";
        CloseStatus closeStatus = CloseStatus.NORMAL;
        when(webSocketSession.getId()).thenReturn(sessionId);

        // Act
        handler.afterConnectionClosed(webSocketSession, closeStatus);

        // Assert
        verify(connectionLifecycleService, times(1)).handleDisconnection(sessionId);
        verifyNoInteractions(sessionManager);
        verifyNoMoreInteractions(connectionLifecycleService);
    }

    @Test
    @DisplayName("Should handle connection closure with GOING_AWAY status")
    void afterConnectionClosed_GoingAway_ShouldCleanup() throws Exception {
        // Arrange
        String sessionId = "test-session-456";
        CloseStatus closeStatus = CloseStatus.GOING_AWAY;
        when(webSocketSession.getId()).thenReturn(sessionId);

        // Act
        handler.afterConnectionClosed(webSocketSession, closeStatus);

        // Assert
        verify(connectionLifecycleService).handleDisconnection(sessionId);
    }

    @Test
    @DisplayName("Should handle connection closure with PROTOCOL_ERROR status")
    void afterConnectionClosed_ProtocolError_ShouldCleanup() throws Exception {
        // Arrange
        String sessionId = "test-session-789";
        CloseStatus closeStatus = CloseStatus.PROTOCOL_ERROR;
        when(webSocketSession.getId()).thenReturn(sessionId);

        // Act
        handler.afterConnectionClosed(webSocketSession, closeStatus);

        // Assert
        verify(connectionLifecycleService).handleDisconnection(sessionId);
    }

    @Test
    @DisplayName("Should handle connection closure with SERVER_ERROR status")
    void afterConnectionClosed_ServerError_ShouldCleanup() throws Exception {
        // Arrange
        String sessionId = "test-session-error";
        CloseStatus closeStatus = CloseStatus.SERVER_ERROR;
        when(webSocketSession.getId()).thenReturn(sessionId);

        // Act
        handler.afterConnectionClosed(webSocketSession, closeStatus);

        // Assert
        verify(connectionLifecycleService).handleDisconnection(sessionId);
    }

    // ==================== Multiple Connections Tests ====================

    @Test
    @DisplayName("Should handle multiple connection closures independently")
    void afterConnectionClosed_MultipleSessions_ShouldHandleIndependently() throws Exception {
        // Arrange
        WebSocketSession session1 = mock(WebSocketSession.class);
        WebSocketSession session2 = mock(WebSocketSession.class);
        WebSocketSession session3 = mock(WebSocketSession.class);

        when(session1.getId()).thenReturn("session-1");
        when(session2.getId()).thenReturn("session-2");
        when(session3.getId()).thenReturn("session-3");

        // Act
        handler.afterConnectionClosed(session1, CloseStatus.NORMAL);
        handler.afterConnectionClosed(session2, CloseStatus.GOING_AWAY);
        handler.afterConnectionClosed(session3, CloseStatus.NORMAL);

        // Assert
        verify(connectionLifecycleService).handleDisconnection("session-1");
        verify(connectionLifecycleService).handleDisconnection("session-2");
        verify(connectionLifecycleService).handleDisconnection("session-3");
    }

    // ==================== Exception Handling Tests ====================

    @Test
    @DisplayName("Should handle exception from ConnectionLifecycleService")
    void afterConnectionClosed_LifecycleServiceThrowsException_ShouldPropagateException()
            throws Exception {
        // Arrange
        String sessionId = "test-session-exception";
        CloseStatus closeStatus = CloseStatus.NORMAL;
        when(webSocketSession.getId()).thenReturn(sessionId);
        doThrow(new RuntimeException("Disconnection handling failed"))
                .when(connectionLifecycleService)
                .handleDisconnection(sessionId);

        // Act & Assert - exception should propagate
        assertThrows(
                RuntimeException.class,
                () -> handler.afterConnectionClosed(webSocketSession, closeStatus));

        // Assert - lifecycle service was called
        verify(connectionLifecycleService).handleDisconnection(sessionId);
    }

    // ==================== Edge Cases ====================

    @Test
    @DisplayName("Should handle custom CloseStatus")
    void afterConnectionClosed_CustomCloseStatus_ShouldHandleGracefully() throws Exception {
        // Arrange
        String sessionId = "test-session-custom";
        CloseStatus customStatus = new CloseStatus(4000, "Custom closure reason");
        when(webSocketSession.getId()).thenReturn(sessionId);

        // Act
        handler.afterConnectionClosed(webSocketSession, customStatus);

        // Assert
        verify(connectionLifecycleService).handleDisconnection(sessionId);
    }

    @Test
    @DisplayName("Should handle connection closure for same session twice")
    void afterConnectionClosed_SameSessionTwice_ShouldHandleBoth() throws Exception {
        // Arrange
        String sessionId = "test-session-double";
        CloseStatus closeStatus = CloseStatus.NORMAL;
        when(webSocketSession.getId()).thenReturn(sessionId);

        // Act
        handler.afterConnectionClosed(webSocketSession, closeStatus);
        handler.afterConnectionClosed(webSocketSession, closeStatus);

        // Assert - should be called twice
        verify(connectionLifecycleService, times(2)).handleDisconnection(sessionId);
    }

    @Test
    @DisplayName("Should only interact with ConnectionLifecycleService during connection closure")
    void afterConnectionClosed_NormalFlow_ShouldOnlyInteractWithExpectedServices()
            throws Exception {
        // Arrange
        String sessionId = "test-session-isolated";
        CloseStatus closeStatus = CloseStatus.NORMAL;
        when(webSocketSession.getId()).thenReturn(sessionId);

        // Act
        handler.afterConnectionClosed(webSocketSession, closeStatus);

        // Assert - only ConnectionLifecycleService should be called
        verify(connectionLifecycleService).handleDisconnection(sessionId);
        verifyNoInteractions(sessionManager);
        verifyNoInteractions(commandHandlerService);
        verifyNoInteractions(messageService);
        verifyNoInteractions(objectMapper);
    }

    // ==================== Close Status Variations ====================

    @Test
    @DisplayName("Should handle POLICY_VIOLATION close status")
    void afterConnectionClosed_PolicyViolation_ShouldCleanup() throws Exception {
        // Arrange
        String sessionId = "test-session-policy";
        CloseStatus closeStatus = CloseStatus.POLICY_VIOLATION;
        when(webSocketSession.getId()).thenReturn(sessionId);

        // Act
        handler.afterConnectionClosed(webSocketSession, closeStatus);

        // Assert
        verify(connectionLifecycleService).handleDisconnection(sessionId);
    }

    @Test
    @DisplayName("Should handle NO_STATUS_CODE close status")
    void afterConnectionClosed_NoStatusCode_ShouldCleanup() throws Exception {
        // Arrange
        String sessionId = "test-session-no-status";
        CloseStatus closeStatus = CloseStatus.NO_STATUS_CODE;
        when(webSocketSession.getId()).thenReturn(sessionId);

        // Act
        handler.afterConnectionClosed(webSocketSession, closeStatus);

        // Assert
        verify(connectionLifecycleService).handleDisconnection(sessionId);
    }

    @Test
    @DisplayName("Should handle NO_CLOSE_FRAME close status")
    void afterConnectionClosed_NoCloseFrame_ShouldCleanup() throws Exception {
        // Arrange
        String sessionId = "test-session-no-frame";
        CloseStatus closeStatus = CloseStatus.NO_CLOSE_FRAME;
        when(webSocketSession.getId()).thenReturn(sessionId);

        // Act
        handler.afterConnectionClosed(webSocketSession, closeStatus);

        // Assert
        verify(connectionLifecycleService).handleDisconnection(sessionId);
    }

    @Test
    @DisplayName("Should handle SESSION_NOT_RELIABLE close status")
    void afterConnectionClosed_SessionNotReliable_ShouldCleanup() throws Exception {
        // Arrange
        String sessionId = "test-session-unreliable";
        CloseStatus closeStatus = CloseStatus.SESSION_NOT_RELIABLE;
        when(webSocketSession.getId()).thenReturn(sessionId);

        // Act
        handler.afterConnectionClosed(webSocketSession, closeStatus);

        // Assert
        verify(connectionLifecycleService).handleDisconnection(sessionId);
    }
}
