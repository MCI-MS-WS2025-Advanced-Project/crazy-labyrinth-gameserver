package mci.dibse.crazylabyrinth.gameserver.integration.management.service.managementserverlifecycleservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.idea.infrastructure.management.client.ManagementServerClient;
import mci.dibse.crazylabyrinth.gameserver.idea.infrastructure.management.dto.GameServerRegistration;
import mci.dibse.crazylabyrinth.gameserver.idea.infrastructure.management.dto.GameServerResponse;
import mci.dibse.crazylabyrinth.gameserver.integration.management.service.ManagementServerLifecycleService;
import mci.dibse.crazylabyrinth.gameserver.service.GameService;
import mci.dibse.crazylabyrinth.gameserver.service.LobbyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for ManagementServerLifecycleService.register() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ManagementServerLifecycleService - Register")
class RegisterTest {

    @Mock private ManagementServerClient client;

    @Mock private LobbyService lobbyService;

    @Mock private GameService gameService;

    private ManagementServerLifecycleService lifecycleService;

    private static final String SERVER_NAME = "Test Server";
    private static final String SERVER_URI = "ws://localhost:9000/game";
    private static final int SERVER_PORT = 9000;
    private static final String WEBSOCKET_ENDPOINT = "/game";
    private static final int MAX_PLAYERS = 4;
    private static final long HEARTBEAT_INTERVAL = 30;
    private static final boolean AUTO_REGISTER = false;

    @BeforeEach
    void setUp() {
        lifecycleService =
                new ManagementServerLifecycleService(
                        client,
                        lobbyService,
                        gameService,
                        SERVER_NAME,
                        SERVER_URI,
                        SERVER_PORT,
                        WEBSOCKET_ENDPOINT,
                        MAX_PLAYERS,
                        HEARTBEAT_INTERVAL,
                        AUTO_REGISTER);
    }

    @Test
    @DisplayName("Should successfully register server when client is configured")
    void register_ClientConfigured_ShouldRegisterSuccessfully() {
        // Arrange
        when(client.isConfigured()).thenReturn(true);
        GameServerResponse response = new GameServerResponse();
        response.setId("server-123");
        when(client.registerServer(any(GameServerRegistration.class))).thenReturn(response);

        // Act
        lifecycleService.register();

        // Assert
        verify(client).isConfigured();
        verify(client).registerServer(any(GameServerRegistration.class));
        assertTrue(lifecycleService.isRegistered());
        assertEquals("server-123", lifecycleService.getRegisteredServerId());
    }

    @Test
    @DisplayName("Should send correct registration data")
    void register_ValidRequest_ShouldSendCorrectData() {
        // Arrange
        when(client.isConfigured()).thenReturn(true);
        GameServerResponse response = new GameServerResponse();
        response.setId("server-456");
        ArgumentCaptor<GameServerRegistration> captor =
                ArgumentCaptor.forClass(GameServerRegistration.class);
        when(client.registerServer(captor.capture())).thenReturn(response);

        // Act
        lifecycleService.register();

        // Assert
        GameServerRegistration registration = captor.getValue();
        assertEquals(SERVER_NAME, registration.getName());
        assertEquals(SERVER_URI, registration.getUri());
        assertEquals(MAX_PLAYERS, registration.getMaxPlayers());
    }

    @Test
    @DisplayName("Should not register when client is not configured")
    void register_ClientNotConfigured_ShouldNotRegister() {
        // Arrange
        when(client.isConfigured()).thenReturn(false);

        // Act
        lifecycleService.register();

        // Assert
        verify(client).isConfigured();
        verify(client, never()).registerServer(any());
        assertFalse(lifecycleService.isRegistered());
        assertNull(lifecycleService.getRegisteredServerId());
    }

    @Test
    @DisplayName("Should not register when already registered")
    void register_AlreadyRegistered_ShouldNotRegisterAgain() {
        // Arrange
        when(client.isConfigured()).thenReturn(true);
        GameServerResponse response = new GameServerResponse();
        response.setId("server-789");
        when(client.registerServer(any(GameServerRegistration.class))).thenReturn(response);

        // First registration
        lifecycleService.register();
        reset(client);

        // Act - attempt second registration
        lifecycleService.register();

        // Assert
        verify(client, never()).isConfigured();
        verify(client, never()).registerServer(any());
        assertEquals("server-789", lifecycleService.getRegisteredServerId());
    }

    @Test
    @DisplayName("Should handle null response from client")
    void register_NullResponse_ShouldNotSetServerId() {
        // Arrange
        when(client.isConfigured()).thenReturn(true);
        when(client.registerServer(any(GameServerRegistration.class))).thenReturn(null);

        // Act
        lifecycleService.register();

        // Assert
        verify(client).registerServer(any(GameServerRegistration.class));
        assertFalse(lifecycleService.isRegistered());
        assertNull(lifecycleService.getRegisteredServerId());
    }

    @Test
    @DisplayName("Should handle response with null ID")
    void register_ResponseWithNullId_ShouldNotSetServerId() {
        // Arrange
        when(client.isConfigured()).thenReturn(true);
        GameServerResponse response = new GameServerResponse();
        response.setId(null);
        when(client.registerServer(any(GameServerRegistration.class))).thenReturn(response);

        // Act
        lifecycleService.register();

        // Assert
        verify(client).registerServer(any(GameServerRegistration.class));
        assertFalse(lifecycleService.isRegistered());
        assertNull(lifecycleService.getRegisteredServerId());
    }

    @Test
    @DisplayName("Should propagate client exception")
    void register_ClientThrowsException_ShouldPropagateException() {
        // Arrange
        when(client.isConfigured()).thenReturn(true);
        when(client.registerServer(any(GameServerRegistration.class)))
                .thenThrow(new RuntimeException("Connection failed"));

        // Act & Assert - should throw
        assertThrows(RuntimeException.class, () -> lifecycleService.register());
        assertFalse(lifecycleService.isRegistered());
    }
}
