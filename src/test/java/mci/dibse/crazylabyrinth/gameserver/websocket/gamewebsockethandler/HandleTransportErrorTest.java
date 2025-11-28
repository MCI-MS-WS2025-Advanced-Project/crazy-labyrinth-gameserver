package mci.dibse.crazylabyrinth.gameserver.websocket.gamewebsockethandler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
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
import org.springframework.web.socket.WebSocketSession;

/**
 * Tests for GameWebSocketHandler.handleTransportError() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GameWebSocketHandler - Handle Transport Error")
class HandleTransportErrorTest {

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

    @Test
    @DisplayName("Should handle IOException gracefully")
    void handleTransportError_IOException_ShouldNotThrow() {
        // Arrange
        String sessionId = "test-session-123";
        when(webSocketSession.getId()).thenReturn(sessionId);
        IOException exception = new IOException("Connection reset");

        // Act & Assert
        assertDoesNotThrow(() -> handler.handleTransportError(webSocketSession, exception));
    }

    @Test
    @DisplayName("Should handle RuntimeException gracefully")
    void handleTransportError_RuntimeException_ShouldNotThrow() {
        // Arrange
        String sessionId = "test-session-456";
        when(webSocketSession.getId()).thenReturn(sessionId);
        RuntimeException exception = new RuntimeException("Unexpected error");

        // Act & Assert
        assertDoesNotThrow(() -> handler.handleTransportError(webSocketSession, exception));
    }

    @Test
    @DisplayName("Should handle multiple transport errors for same session")
    void handleTransportError_MultipleErrors_ShouldHandleAll() {
        // Arrange
        String sessionId = "test-session-multi";
        when(webSocketSession.getId()).thenReturn(sessionId);
        IOException error1 = new IOException("Error 1");
        IOException error2 = new IOException("Error 2");

        // Act & Assert
        assertDoesNotThrow(() -> handler.handleTransportError(webSocketSession, error1));
        assertDoesNotThrow(() -> handler.handleTransportError(webSocketSession, error2));
    }

    @Test
    @DisplayName("Should handle transport error for different sessions")
    void handleTransportError_DifferentSessions_ShouldHandleAll() {
        // Arrange
        @SuppressWarnings("resource")
        WebSocketSession session1 = mock(WebSocketSession.class);
        @SuppressWarnings("resource")
        WebSocketSession session2 = mock(WebSocketSession.class);
        when(session1.getId()).thenReturn("session-1");
        when(session2.getId()).thenReturn("session-2");
        IOException error = new IOException("Connection error");

        // Act & Assert
        assertDoesNotThrow(() -> handler.handleTransportError(session1, error));
        assertDoesNotThrow(() -> handler.handleTransportError(session2, error));
    }

    @Test
    @DisplayName("Should not interact with other services during transport error")
    void handleTransportError_AnyError_ShouldNotInteractWithServices() {
        // Arrange
        String sessionId = "test-session-isolated";
        when(webSocketSession.getId()).thenReturn(sessionId);
        IOException exception = new IOException("Test error");

        // Act
        assertDoesNotThrow(() -> handler.handleTransportError(webSocketSession, exception));

        // Assert - only logging should occur, no service interactions
        verifyNoInteractions(commandHandlerService);
        verifyNoInteractions(messageService);
        verifyNoInteractions(connectionLifecycleService);
        verifyNoInteractions(sessionManager);
    }

    @Test
    @DisplayName("Should handle error with nested cause")
    void handleTransportError_NestedCause_ShouldNotThrow() {
        // Arrange
        String sessionId = "test-session-nested";
        when(webSocketSession.getId()).thenReturn(sessionId);
        Exception rootCause = new RuntimeException("Root cause");
        IOException exception = new IOException("Wrapper exception", rootCause);

        // Act & Assert
        assertDoesNotThrow(() -> handler.handleTransportError(webSocketSession, exception));
    }
}
