package mci.dibse.crazylabyrinth.gameserver.service.eventmessageservice;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event.ActionErrorEvent;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event.Event;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event.LobbyStateEvent;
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
 * Tests for EventMessageService.sendToPlayer() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("EventMessageService - Send To Player")
class SendEventToPlayerTest {

    @Mock private SessionManager sessionManager;

    @Mock private ObjectMapper objectMapper;

    private EventMessageService eventMessageService;

    @BeforeEach
    void setUp() {
        eventMessageService = new EventMessageServiceImpl(sessionManager, objectMapper);
    }

    @Test
    @DisplayName("Should send event to specific player successfully")
    void sendToPlayer_ValidPlayerIdAndEvent_ShouldSendMessage() throws Exception {
        // Arrange
        String playerId = "player-1";
        Event event = new ActionErrorEvent(ErrorCode.GENERAL, "Test error");
        String expectedJson = "{\"type\":\"ACTION_ERROR\",\"message\":\"Test error\"}";
        when(objectMapper.writeValueAsString(event)).thenReturn(expectedJson);

        // Act
        eventMessageService.sendEventToPlayer(playerId, event);

        // Assert
        verify(objectMapper).writeValueAsString(event);
        verify(sessionManager).sendToPlayer(playerId, expectedJson);
    }

    @Test
    @DisplayName("Should send lobby state event to player")
    void sendToPlayer_LobbyStateEvent_ShouldSerializeAndSend() throws Exception {
        // Arrange
        String playerId = "player-2";
        Event event = new LobbyStateEvent();
        String expectedJson = "{\"type\":\"LOBBY_STATE\"}";
        when(objectMapper.writeValueAsString(event)).thenReturn(expectedJson);

        // Act
        eventMessageService.sendEventToPlayer(playerId, event);

        // Assert
        verify(objectMapper).writeValueAsString(event);
        verify(sessionManager).sendToPlayer(playerId, expectedJson);
    }

    @Test
    @DisplayName("Should handle Jackson serialization exception gracefully")
    void sendToPlayer_SerializationException_ShouldHandleGracefully() throws Exception {
        // Arrange
        String playerId = "player-3";
        Event event = new ActionErrorEvent(ErrorCode.GENERAL, "Test error");
        when(objectMapper.writeValueAsString(event))
                .thenThrow(new RuntimeException("Serialization failed"));

        // Act
        eventMessageService.sendEventToPlayer(playerId, event);

        // Assert
        verify(objectMapper).writeValueAsString(event);
        verify(sessionManager, never()).sendToPlayer(anyString(), anyString());
    }

    @Test
    @DisplayName("Should handle SessionManager exception gracefully")
    void sendToPlayer_SessionManagerException_ShouldHandleGracefully() throws Exception {
        // Arrange
        String playerId = "player-4";
        Event event = new ActionErrorEvent(ErrorCode.GENERAL, "Test error");
        String expectedJson = "{\"type\":\"ACTION_ERROR\",\"message\":\"Test error\"}";
        when(objectMapper.writeValueAsString(event)).thenReturn(expectedJson);
        doThrow(new RuntimeException("Session not found"))
                .when(sessionManager)
                .sendToPlayer(playerId, expectedJson);

        // Act
        eventMessageService.sendEventToPlayer(playerId, event);

        // Assert
        verify(objectMapper).writeValueAsString(event);
        verify(sessionManager).sendToPlayer(playerId, expectedJson);
    }

    @Test
    @DisplayName("Should send event to multiple different players")
    void sendToPlayer_MultiplePlayers_ShouldSendToEach() throws Exception {
        // Arrange
        String player1 = "player-1";
        String player2 = "player-2";
        Event event1 = new ActionErrorEvent(ErrorCode.GENERAL, "Error 1");
        Event event2 = new ActionErrorEvent(ErrorCode.GENERAL, "Error 2");
        String json1 = "{\"type\":\"ACTION_ERROR\",\"message\":\"Error 1\"}";
        String json2 = "{\"type\":\"ACTION_ERROR\",\"message\":\"Error 2\"}";
        when(objectMapper.writeValueAsString(event1)).thenReturn(json1);
        when(objectMapper.writeValueAsString(event2)).thenReturn(json2);

        // Act
        eventMessageService.sendEventToPlayer(player1, event1);
        eventMessageService.sendEventToPlayer(player2, event2);

        // Assert
        verify(sessionManager).sendToPlayer(player1, json1);
        verify(sessionManager).sendToPlayer(player2, json2);
    }

    @Test
    @DisplayName("Should handle null playerId")
    void sendToPlayer_NullPlayerId_ShouldAttemptToSend() throws Exception {
        // Arrange
        Event event = new ActionErrorEvent(ErrorCode.GENERAL, "Test error");
        String expectedJson = "{\"type\":\"ACTION_ERROR\",\"message\":\"Test error\"}";
        when(objectMapper.writeValueAsString(event)).thenReturn(expectedJson);

        // Act
        eventMessageService.sendEventToPlayer(null, event);

        // Assert
        verify(objectMapper).writeValueAsString(event);
        verify(sessionManager).sendToPlayer(null, expectedJson);
    }

    @Test
    @DisplayName("Should handle empty playerId")
    void sendToPlayer_EmptyPlayerId_ShouldAttemptToSend() throws Exception {
        // Arrange
        String playerId = "";
        Event event = new ActionErrorEvent(ErrorCode.GENERAL, "Test error");
        String expectedJson = "{\"type\":\"ACTION_ERROR\",\"message\":\"Test error\"}";
        when(objectMapper.writeValueAsString(event)).thenReturn(expectedJson);

        // Act
        eventMessageService.sendEventToPlayer(playerId, event);

        // Assert
        verify(objectMapper).writeValueAsString(event);
        verify(sessionManager).sendToPlayer(playerId, expectedJson);
    }
}
