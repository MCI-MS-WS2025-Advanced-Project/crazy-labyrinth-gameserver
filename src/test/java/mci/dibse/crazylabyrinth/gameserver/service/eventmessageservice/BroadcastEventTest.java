package mci.dibse.crazylabyrinth.gameserver.service.eventmessageservice;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Collections;

import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event.*;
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
 * Tests for EventMessageService.broadcast() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("EventMessageService - Broadcast")
class BroadcastEventTest {

    @Mock private SessionManager sessionManager;

    @Mock private ObjectMapper objectMapper;

    private EventMessageService eventMessageService;

    @BeforeEach
    void setUp() {
        eventMessageService = new EventMessageServiceImpl(sessionManager, objectMapper);
    }

    @Test
    @DisplayName("Should broadcast event to all clients successfully")
    void broadcast_ValidEvent_ShouldBroadcastMessage() throws Exception {
        // Arrange
        Event event = new LobbyStateEvent();
        String expectedJson = "{\"type\":\"LOBBY_STATE\"}";
        when(objectMapper.writeValueAsString(event)).thenReturn(expectedJson);

        // Act
        eventMessageService.broadcastEvent(event);

        // Assert
        verify(objectMapper).writeValueAsString(event);
        verify(sessionManager).broadcast(expectedJson);
    }

    @Test
    @DisplayName("Should broadcast GameStarted event")
    void broadcast_GameStartedEvent_ShouldSerializeAndBroadcast() throws Exception {
        // Arrange
        Event event = new GameStartedEvent();
        String expectedJson = "{\"type\":\"GAME_STARTED\"}";
        when(objectMapper.writeValueAsString(event)).thenReturn(expectedJson);

        // Act
        eventMessageService.broadcastEvent(event);

        // Assert
        verify(objectMapper).writeValueAsString(event);
        verify(sessionManager).broadcast(expectedJson);
    }

    @Test
    @DisplayName("Should broadcast LobbyState event")
    void broadcast_LobbyStateEvent_ShouldSerializeAndBroadcast() throws Exception {
        // Arrange
        Event event = new LobbyStateEvent();
        String expectedJson = "{\"type\":\"LOBBY_STATE\"}";
        when(objectMapper.writeValueAsString(event)).thenReturn(expectedJson);

        // Act
        eventMessageService.broadcastEvent(event);

        // Assert
        verify(objectMapper).writeValueAsString(event);
        verify(sessionManager).broadcast(expectedJson);
    }

    @Test
    @DisplayName("Should broadcast PlayerDisconnected event")
    void broadcast_PlayerDisconnectedEvent_ShouldSerializeAndBroadcast() throws Exception {
        // Arrange
        Event event = new PlayerDisconnectedEvent("player-1");
        String expectedJson = "{\"type\":\"PLAYER_DISCONNECTED\",\"playerId\":\"player-1\"}";
        when(objectMapper.writeValueAsString(event)).thenReturn(expectedJson);

        // Act
        eventMessageService.broadcastEvent(event);

        // Assert
        verify(objectMapper).writeValueAsString(event);
        verify(sessionManager).broadcast(expectedJson);
    }

    @Test
    @DisplayName("Should broadcast GameOver event")
    void broadcast_GameOverEvent_ShouldSerializeAndBroadcast() throws Exception {
        // Arrange
        Event event = new GameOverEvent("player-1", Collections.emptyList());
        String expectedJson = "{\"type\":\"GAME_OVER\",\"winnerId\":\"player-1\"}";
        when(objectMapper.writeValueAsString(event)).thenReturn(expectedJson);

        // Act
        eventMessageService.broadcastEvent(event);

        // Assert
        verify(objectMapper).writeValueAsString(event);
        verify(sessionManager).broadcast(expectedJson);
    }

    @Test
    @DisplayName("Should handle Jackson serialization exception gracefully")
    void broadcast_SerializationException_ShouldHandleGracefully() throws Exception {
        // Arrange
        Event event = new LobbyStateEvent();
        when(objectMapper.writeValueAsString(event))
                .thenThrow(new RuntimeException("Serialization failed"));

        // Act
        eventMessageService.broadcastEvent(event);

        // Assert
        verify(objectMapper).writeValueAsString(event);
        verify(sessionManager, never()).broadcast(anyString());
    }

    @Test
    @DisplayName("Should handle SessionManager exception gracefully")
    void broadcast_SessionManagerException_ShouldHandleGracefully() throws Exception {
        // Arrange
        Event event = new LobbyStateEvent();
        String expectedJson = "{\"type\":\"LOBBY_STATE\"}";
        when(objectMapper.writeValueAsString(event)).thenReturn(expectedJson);
        doThrow(new RuntimeException("Broadcast failed"))
                .when(sessionManager)
                .broadcast(expectedJson);

        // Act
        eventMessageService.broadcastEvent(event);

        // Assert
        verify(objectMapper).writeValueAsString(event);
        verify(sessionManager).broadcast(expectedJson);
    }

    @Test
    @DisplayName("Should broadcast multiple different events sequentially")
    void broadcast_MultipleEvents_ShouldBroadcastEach() throws Exception {
        // Arrange
        Event event1 = new LobbyStateEvent();
        Event event2 = new GameStartedEvent();
        String json1 = "{\"type\":\"LOBBY_STATE\"}";
        String json2 = "{\"type\":\"GAME_STARTED\"}";
        when(objectMapper.writeValueAsString(event1)).thenReturn(json1);
        when(objectMapper.writeValueAsString(event2)).thenReturn(json2);

        // Act
        eventMessageService.broadcastEvent(event1);
        eventMessageService.broadcastEvent(event2);

        // Assert
        verify(sessionManager).broadcast(json1);
        verify(sessionManager).broadcast(json2);
    }

    @Test
    @DisplayName("Should broadcast same event multiple times")
    void broadcast_SameEventMultipleTimes_ShouldBroadcastEachTime() throws Exception {
        // Arrange
        Event event = new LobbyStateEvent();
        String expectedJson = "{\"type\":\"LOBBY_STATE\"}";
        when(objectMapper.writeValueAsString(event)).thenReturn(expectedJson);

        // Act
        eventMessageService.broadcastEvent(event);
        eventMessageService.broadcastEvent(event);

        // Assert
        verify(objectMapper, times(2)).writeValueAsString(event);
        verify(sessionManager, times(2)).broadcast(expectedJson);
    }

    @Test
    @DisplayName("Should broadcast ActionError event to all clients")
    void broadcast_ActionErrorEvent_ShouldSerializeAndBroadcast() throws Exception {
        // Arrange
        Event event = new ActionErrorEvent(ErrorCode.GENERAL, "Test error message");
        String expectedJson = "{\"type\":\"ACTION_ERROR\",\"message\":\"Test error message\"}";
        when(objectMapper.writeValueAsString(event)).thenReturn(expectedJson);

        // Act
        eventMessageService.broadcastEvent(event);

        // Assert
        verify(objectMapper).writeValueAsString(event);
        verify(sessionManager).broadcast(expectedJson);
    }

    @Test
    @DisplayName("Should serialize complex event and broadcast")
    void broadcast_ComplexEvent_ShouldSerializeAndBroadcast() throws Exception {
        // Arrange
        Event event = new GameStateUpdateEvent();
        String expectedJson = "{\"type\":\"GAME_STATE_UPDATE\",\"gameState\":{}}";
        when(objectMapper.writeValueAsString(event)).thenReturn(expectedJson);

        // Act
        eventMessageService.broadcastEvent(event);

        // Assert
        verify(objectMapper).writeValueAsString(event);
        verify(sessionManager).broadcast(expectedJson);
    }
}
