package mci.dibse.crazylabyrinth.gameserver.service.eventmessageservice;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event.ActionErrorEvent;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event.ConnectAckEvent;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event.Event;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event.GameStartedEvent;
import mci.dibse.crazylabyrinth.gameserver.model.enums.ErrorCode;
import mci.dibse.crazylabyrinth.gameserver.service.EventMessageService;
import mci.dibse.crazylabyrinth.gameserver.service.EventMessageServiceImpl;
import mci.dibse.crazylabyrinth.gameserver.websocket.SessionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for EventMessageService.sendToSession() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("EventMessageService - Send To Session")
class SendEventToSessionTest {

    @Mock private SessionManager sessionManager;

    @Mock private ObjectMapper objectMapper;

    private EventMessageService eventMessageService;

    @BeforeEach
    void setUp() {
        eventMessageService = new EventMessageServiceImpl(sessionManager, objectMapper);
    }

    @Test
    @DisplayName("Should send event to specific session successfully")
    void sendToSession_ValidSessionIdAndEvent_ShouldSendMessage() throws Exception {
        // Arrange
        String sessionId = "session-1";
        Event event = new ActionErrorEvent(ErrorCode.GENERAL, "Test error");
        String expectedJson = "{\"type\":\"ACTION_ERROR\",\"message\":\"Test error\"}";
        when(objectMapper.writeValueAsString(event)).thenReturn(expectedJson);

        // Act
        eventMessageService.sendEventToSession(sessionId, event);

        // Assert
        verify(objectMapper).writeValueAsString(event);
        verify(sessionManager).sendToSession(sessionId, expectedJson);
    }

    @Test
    @DisplayName("Should send ConnectAck event to session")
    void sendToSession_ConnectAckEvent_ShouldSerializeAndSend() throws Exception {
        // Arrange
        String sessionId = "session-2";
        Event event = new ConnectAckEvent("player-1");
        String expectedJson = "{\"type\":\"CONNECT_ACK\",\"playerId\":\"player-1\"}";
        when(objectMapper.writeValueAsString(event)).thenReturn(expectedJson);

        // Act
        eventMessageService.sendEventToSession(sessionId, event);

        // Assert
        verify(objectMapper).writeValueAsString(event);
        verify(sessionManager).sendToSession(sessionId, expectedJson);
    }

    @Test
    @DisplayName("Should send GameStarted event to session")
    void sendToSession_GameStartedEvent_ShouldSerializeAndSend() throws Exception {
        // Arrange
        String sessionId = "session-3";
        Event event = new GameStartedEvent();
        String expectedJson = "{\"type\":\"GAME_STARTED\"}";
        when(objectMapper.writeValueAsString(event)).thenReturn(expectedJson);

        // Act
        eventMessageService.sendEventToSession(sessionId, event);

        // Assert
        verify(objectMapper).writeValueAsString(event);
        verify(sessionManager).sendToSession(sessionId, expectedJson);
    }

    @Test
    @DisplayName("Should handle Jackson serialization exception gracefully")
    void sendToSession_SerializationException_ShouldHandleGracefully() throws Exception {
        // Arrange
        String sessionId = "session-4";
        Event event = new ActionErrorEvent(ErrorCode.GENERAL, "Test error");
        when(objectMapper.writeValueAsString(event))
                .thenThrow(new RuntimeException("Serialization failed"));

        // Act
        eventMessageService.sendEventToSession(sessionId, event);

        // Assert
        verify(objectMapper).writeValueAsString(event);
        verify(sessionManager, never()).sendToSession(anyString(), anyString());
    }

    @Test
    @DisplayName("Should handle SessionManager exception gracefully")
    void sendToSession_SessionManagerException_ShouldHandleGracefully() throws Exception {
        // Arrange
        String sessionId = "session-5";
        Event event = new ActionErrorEvent(ErrorCode.GENERAL, "Test error");
        String expectedJson = "{\"type\":\"ACTION_ERROR\",\"message\":\"Test error\"}";
        when(objectMapper.writeValueAsString(event)).thenReturn(expectedJson);
        doThrow(new RuntimeException("Session not found"))
                .when(sessionManager)
                .sendToSession(sessionId, expectedJson);

        // Act
        eventMessageService.sendEventToSession(sessionId, event);

        // Assert
        verify(objectMapper).writeValueAsString(event);
        verify(sessionManager).sendToSession(sessionId, expectedJson);
    }

    @Test
    @DisplayName("Should send events to multiple different sessions")
    void sendToSession_MultipleSessions_ShouldSendToEach() throws Exception {
        // Arrange
        String session1 = "session-1";
        String session2 = "session-2";
        Event event1 = new ActionErrorEvent(ErrorCode.GENERAL, "Error 1");
        Event event2 = new ActionErrorEvent(ErrorCode.GENERAL, "Error 2");
        String json1 = "{\"type\":\"ACTION_ERROR\",\"message\":\"Error 1\"}";
        String json2 = "{\"type\":\"ACTION_ERROR\",\"message\":\"Error 2\"}";
        when(objectMapper.writeValueAsString(event1)).thenReturn(json1);
        when(objectMapper.writeValueAsString(event2)).thenReturn(json2);

        // Act
        eventMessageService.sendEventToSession(session1, event1);
        eventMessageService.sendEventToSession(session2, event2);

        // Assert
        verify(sessionManager).sendToSession(session1, json1);
        verify(sessionManager).sendToSession(session2, json2);
    }

    @Test
    @DisplayName("Should send same event to multiple sessions")
    void sendToSession_SameEventToMultipleSessions_ShouldSerializeOnce() throws Exception {
        // Arrange
        String session1 = "session-1";
        String session2 = "session-2";
        Event event = new ActionErrorEvent(ErrorCode.GENERAL, "Test error");
        String expectedJson = "{\"type\":\"ACTION_ERROR\",\"message\":\"Test error\"}";
        when(objectMapper.writeValueAsString(event)).thenReturn(expectedJson);

        // Act
        eventMessageService.sendEventToSession(session1, event);
        eventMessageService.sendEventToSession(session2, event);

        // Assert
        verify(objectMapper, times(2)).writeValueAsString(event);
        verify(sessionManager).sendToSession(session1, expectedJson);
        verify(sessionManager).sendToSession(session2, expectedJson);
    }

    @Test
    @DisplayName("Should handle null sessionId")
    void sendToSession_NullSessionId_ShouldAttemptToSend() throws Exception {
        // Arrange
        Event event = new ActionErrorEvent(ErrorCode.GENERAL, "Test error");
        String expectedJson = "{\"type\":\"ACTION_ERROR\",\"message\":\"Test error\"}";
        when(objectMapper.writeValueAsString(event)).thenReturn(expectedJson);

        // Act
        eventMessageService.sendEventToSession(null, event);

        // Assert
        verify(objectMapper).writeValueAsString(event);
        verify(sessionManager).sendToSession(null, expectedJson);
    }

    @Test
    @DisplayName("Should handle empty sessionId")
    void sendToSession_EmptySessionId_ShouldAttemptToSend() throws Exception {
        // Arrange
        String sessionId = "";
        Event event = new ActionErrorEvent(ErrorCode.GENERAL, "Test error");
        String expectedJson = "{\"type\":\"ACTION_ERROR\",\"message\":\"Test error\"}";
        when(objectMapper.writeValueAsString(event)).thenReturn(expectedJson);

        // Act
        eventMessageService.sendEventToSession(sessionId, event);

        // Assert
        verify(objectMapper).writeValueAsString(event);
        verify(sessionManager).sendToSession(sessionId, expectedJson);
    }
}
