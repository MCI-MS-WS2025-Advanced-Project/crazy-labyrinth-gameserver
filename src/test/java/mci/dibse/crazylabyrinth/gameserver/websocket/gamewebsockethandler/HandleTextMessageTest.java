package mci.dibse.crazylabyrinth.gameserver.websocket.gamewebsockethandler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.command.Command;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.command.ConnectCommand;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event.ActionErrorEvent;
import mci.dibse.crazylabyrinth.gameserver.model.enums.ErrorCode;
import mci.dibse.crazylabyrinth.gameserver.service.CommandHandlerService;
import mci.dibse.crazylabyrinth.gameserver.service.ConnectionLifecycleService;
import mci.dibse.crazylabyrinth.gameserver.service.EventMessageService;
import mci.dibse.crazylabyrinth.gameserver.websocket.GameWebSocketHandler;
import mci.dibse.crazylabyrinth.gameserver.websocket.SessionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

/**
 * Tests for message handling in GameWebSocketHandler.
 * Tests the handleTextMessage method with various command types.
 */
@DisplayName("GameWebSocketHandler - Message Handling Tests")
@ExtendWith(MockitoExtension.class)
class HandleTextMessageTest {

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

    // ==================== General Message Handling Tests ====================

    @Test
    @DisplayName("Should parse valid message and delegate to command handler")
    void testHandleTextMessage_ValidMessage() throws Exception {
        // Arrange
        String sessionId = "test-session-123";
        String messagePayload = "{\"type\":\"CONNECT\",\"username\":\"testUser\"}";
        TextMessage message = new TextMessage(messagePayload);
        ConnectCommand command = new ConnectCommand("testUser", "player-123");

        when(webSocketSession.getId()).thenReturn(sessionId);
        when(objectMapper.readValue(messagePayload, Command.class)).thenReturn(command);

        // Act
        handler.handleTextMessage(webSocketSession, message);

        // Assert
        verify(objectMapper).readValue(messagePayload, Command.class);
        verify(commandHandlerService).handleCommand(sessionId, command);
        verifyNoInteractions(messageService);
    }

    @Test
    @DisplayName("Should send error event when message parsing fails")
    void testHandleTextMessage_InvalidJson() throws Exception {
        // Arrange
        String sessionId = "test-session-456";
        String invalidPayload = "{invalid json}";
        TextMessage message = new TextMessage(invalidPayload);

        when(webSocketSession.getId()).thenReturn(sessionId);
        when(objectMapper.readValue(invalidPayload, Command.class))
                .thenThrow(new com.fasterxml.jackson.core.JsonParseException(null, "Invalid JSON"));

        // Act
        handler.handleTextMessage(webSocketSession, message);

        // Assert
        ArgumentCaptor<ActionErrorEvent> eventCaptor =
                ArgumentCaptor.forClass(ActionErrorEvent.class);
        verify(messageService).sendEventToSession(eq(sessionId), eventCaptor.capture());

        ActionErrorEvent errorEvent = eventCaptor.getValue();
        assertEquals(ErrorCode.GENERAL, errorEvent.getErrorCode());
        assertEquals("Invalid message format", errorEvent.getMessage());
    }

    @Test
    @DisplayName("Should send error event when message has invalid format")
    void testHandleTextMessage_InvalidFormat() throws Exception {
        // Arrange
        String sessionId = "test-session-789";
        String invalidPayload = "not a json object";
        TextMessage message = new TextMessage(invalidPayload);

        when(webSocketSession.getId()).thenReturn(sessionId);
        when(objectMapper.readValue(invalidPayload, Command.class))
                .thenThrow(new RuntimeException("Unexpected format"));

        // Act
        handler.handleTextMessage(webSocketSession, message);

        // Assert
        verify(messageService).sendEventToSession(eq(sessionId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should handle empty message payload")
    void testHandleTextMessage_EmptyPayload() throws Exception {
        // Arrange
        String sessionId = "test-session-empty";
        String emptyPayload = "";
        TextMessage message = new TextMessage(emptyPayload);

        when(webSocketSession.getId()).thenReturn(sessionId);
        when(objectMapper.readValue(emptyPayload, Command.class))
                .thenThrow(new RuntimeException("Empty payload"));

        // Act
        handler.handleTextMessage(webSocketSession, message);

        // Assert
        verify(messageService).sendEventToSession(eq(sessionId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should handle command handler exception")
    void testHandleTextMessage_CommandHandlerThrowsException() throws Exception {
        // Arrange
        String sessionId = "test-session-error";
        String messagePayload = "{\"type\":\"CONNECT\"}";
        TextMessage message = new TextMessage(messagePayload);
        ConnectCommand command = new ConnectCommand();

        when(webSocketSession.getId()).thenReturn(sessionId);
        when(objectMapper.readValue(messagePayload, Command.class)).thenReturn(command);
        doThrow(new RuntimeException("Command processing error"))
                .when(commandHandlerService)
                .handleCommand(sessionId, command);

        // Act
        handler.handleTextMessage(webSocketSession, message);

        // Assert
        verify(commandHandlerService).handleCommand(sessionId, command);
        verify(messageService).sendEventToSession(eq(sessionId), any(ActionErrorEvent.class));
    }

    // ==================== Edge Cases ====================

    @Test
    @DisplayName("Should handle very large message payload")
    void testHandleTextMessage_VeryLargePayload() throws Exception {
        // Arrange
        String sessionId = "test-session-large";
        String largePayload = "{\"type\":\"CONNECT\",\"username\":\"" + "a".repeat(10000) + "\"}";
        TextMessage message = new TextMessage(largePayload);

        when(webSocketSession.getId()).thenReturn(sessionId);
        when(objectMapper.readValue(largePayload, Command.class))
                .thenThrow(new RuntimeException("Payload too large"));

        // Act
        handler.handleTextMessage(webSocketSession, message);

        // Assert
        verify(messageService).sendEventToSession(eq(sessionId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should handle message with special characters")
    void testHandleTextMessage_SpecialCharacters() throws Exception {
        // Arrange
        String sessionId = "test-session-special";
        String messagePayload = "{\"type\":\"CONNECT\",\"username\":\"test\\u0000User\\n\\r\\t\"}";
        TextMessage message = new TextMessage(messagePayload);
        ConnectCommand command = new ConnectCommand("test\u0000User\n\r\t", "player-123");

        when(webSocketSession.getId()).thenReturn(sessionId);
        when(objectMapper.readValue(messagePayload, Command.class)).thenReturn(command);

        // Act
        handler.handleTextMessage(webSocketSession, message);

        // Assert
        verify(commandHandlerService).handleCommand(sessionId, command);
    }

    @Test
    @DisplayName("Should handle null session ID gracefully")
    void testHandleTextMessage_NullSessionId() throws Exception {
        // Arrange
        String messagePayload = "{\"type\":\"CONNECT\"}";
        TextMessage message = new TextMessage(messagePayload);

        when(webSocketSession.getId()).thenReturn(null);

        // Act
        handler.handleTextMessage(webSocketSession, message);

        // Assert
        // Should handle gracefully - verify no NPE is thrown
        verify(objectMapper).readValue(anyString(), eq(Command.class));
    }

    @Test
    @DisplayName("Should handle malformed JSON with valid structure but missing fields")
    void testHandleTextMessage_MissingRequiredFields() throws Exception {
        // Arrange
        String sessionId = "test-session-missing";
        String incompletePayload = "{\"type\":\"CONNECT\"}"; // Missing username
        TextMessage message = new TextMessage(incompletePayload);

        when(webSocketSession.getId()).thenReturn(sessionId);
        when(objectMapper.readValue(incompletePayload, Command.class))
                .thenThrow(
                        new com.fasterxml.jackson.databind.JsonMappingException(
                                null, "Missing required field"));

        // Act
        handler.handleTextMessage(webSocketSession, message);

        // Assert
        verify(messageService).sendEventToSession(eq(sessionId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should handle whitespace-only payload")
    void testHandleTextMessage_WhitespacePayload() throws Exception {
        // Arrange
        String sessionId = "test-session-whitespace";
        String whitespacePayload = "   \n\t  ";
        TextMessage message = new TextMessage(whitespacePayload);

        when(webSocketSession.getId()).thenReturn(sessionId);
        when(objectMapper.readValue(whitespacePayload, Command.class))
                .thenThrow(new RuntimeException("Invalid payload"));

        // Act
        handler.handleTextMessage(webSocketSession, message);

        // Assert
        verify(messageService).sendEventToSession(eq(sessionId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should handle JSON array instead of object")
    void testHandleTextMessage_JsonArray() throws Exception {
        // Arrange
        String sessionId = "test-session-array";
        String arrayPayload = "[{\"type\":\"CONNECT\"}]";
        TextMessage message = new TextMessage(arrayPayload);

        when(webSocketSession.getId()).thenReturn(sessionId);
        when(objectMapper.readValue(arrayPayload, Command.class))
                .thenThrow(new RuntimeException("Expected object, got array"));

        // Act
        handler.handleTextMessage(webSocketSession, message);

        // Assert
        verify(messageService).sendEventToSession(eq(sessionId), any(ActionErrorEvent.class));
    }
}
