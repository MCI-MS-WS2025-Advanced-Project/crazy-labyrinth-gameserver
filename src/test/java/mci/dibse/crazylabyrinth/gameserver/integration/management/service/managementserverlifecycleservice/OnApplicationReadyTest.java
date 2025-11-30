package mci.dibse.crazylabyrinth.gameserver.integration.management.service.managementserverlifecycleservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.idea.infrastructure.management.client.ManagementServerClient;
import mci.dibse.crazylabyrinth.gameserver.idea.infrastructure.management.dto.GameServerResponse;
import mci.dibse.crazylabyrinth.gameserver.integration.management.service.ManagementServerLifecycleService;
import mci.dibse.crazylabyrinth.gameserver.service.GameService;
import mci.dibse.crazylabyrinth.gameserver.service.LobbyService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for ManagementServerLifecycleService.onApplicationReady() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ManagementServerLifecycleService - On Application Ready")
class OnApplicationReadyTest {

    @Mock private ManagementServerClient client;

    @Mock private LobbyService lobbyService;

    @Mock private GameService gameService;

    private static final String SERVER_NAME = "Test Server";
    private static final String SERVER_URI = "ws://localhost:9000/game";
    private static final int SERVER_PORT = 9000;
    private static final String WEBSOCKET_ENDPOINT = "/game";
    private static final int MAX_PLAYERS = 4;
    private static final long HEARTBEAT_INTERVAL = 30;

    @Test
    @DisplayName("Should register when auto-register is enabled and client is configured")
    void onApplicationReady_AutoRegisterEnabledAndConfigured_ShouldRegister() {
        // Arrange
        when(client.isConfigured()).thenReturn(true);
        GameServerResponse response = new GameServerResponse();
        response.setId("server-123");
        when(client.registerServer(any())).thenReturn(response);

        ManagementServerLifecycleService lifecycleService =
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
                        true);

        // Act
        lifecycleService.onApplicationReady();

        // Assert
        verify(client, atLeast(1)).isConfigured();
        verify(client).registerServer(any());
        assertTrue(lifecycleService.isRegistered());
    }

    @Test
    @DisplayName("Should not register when auto-register is disabled")
    void onApplicationReady_AutoRegisterDisabled_ShouldNotRegister() {
        // Arrange
        ManagementServerLifecycleService lifecycleService =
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
                        false // auto-register disabled
                        );

        // Act
        lifecycleService.onApplicationReady();

        // Assert
        verify(client, never()).isConfigured();
        verify(client, never()).registerServer(any());
        assertFalse(lifecycleService.isRegistered());
    }

    @Test
    @DisplayName("Should not register when client is not configured")
    void onApplicationReady_ClientNotConfigured_ShouldNotRegister() {
        // Arrange
        when(client.isConfigured()).thenReturn(false);

        ManagementServerLifecycleService lifecycleService =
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
                        true // auto-register enabled but client not configured
                        );

        // Act
        lifecycleService.onApplicationReady();

        // Assert
        verify(client).isConfigured();
        verify(client, never()).registerServer(any());
        assertFalse(lifecycleService.isRegistered());
    }

    @Test
    @DisplayName("Should handle registration failure gracefully")
    void onApplicationReady_RegistrationFails_ShouldHandleGracefully() {
        // Arrange
        when(client.isConfigured()).thenReturn(true);
        when(client.registerServer(any())).thenReturn(null);

        ManagementServerLifecycleService lifecycleService =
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
                        true);

        // Act
        lifecycleService.onApplicationReady();

        // Assert
        verify(client).registerServer(any());
        assertFalse(lifecycleService.isRegistered());
    }

    @Test
    @DisplayName("Should propagate exception during registration")
    void onApplicationReady_RegistrationThrowsException_ShouldPropagateException() {
        // Arrange
        when(client.isConfigured()).thenReturn(true);
        when(client.registerServer(any())).thenThrow(new RuntimeException("Connection failed"));

        ManagementServerLifecycleService lifecycleService =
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
                        true);

        // Act & Assert - should throw
        assertThrows(RuntimeException.class, lifecycleService::onApplicationReady);
        assertFalse(lifecycleService.isRegistered());
    }

    @Test
    @DisplayName("Should only register once even if called multiple times")
    void onApplicationReady_CalledMultipleTimes_ShouldRegisterOnce() {
        // Arrange
        when(client.isConfigured()).thenReturn(true);
        GameServerResponse response = new GameServerResponse();
        response.setId("server-456");
        when(client.registerServer(any())).thenReturn(response);

        ManagementServerLifecycleService lifecycleService =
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
                        true);

        // Act
        lifecycleService.onApplicationReady();
        lifecycleService.onApplicationReady();
        lifecycleService.onApplicationReady();

        // Assert - should only call register once (first call registers, subsequent calls see it's
        // already registered)
        verify(client, times(1)).registerServer(any());
        assertTrue(lifecycleService.isRegistered());
        assertEquals("server-456", lifecycleService.getRegisteredServerId());
    }

    @Test
    @DisplayName("Should work with different auto-register values")
    void onApplicationReady_DifferentAutoRegisterValues_ShouldBehaveDifferently() {
        // Test with auto-register true
        when(client.isConfigured()).thenReturn(true);
        GameServerResponse response = new GameServerResponse();
        response.setId("server-789");
        when(client.registerServer(any())).thenReturn(response);

        ManagementServerLifecycleService service1 =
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
                        true);
        service1.onApplicationReady();
        assertTrue(service1.isRegistered());

        // Test with auto-register false
        ManagementServerLifecycleService service2 =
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
                        false);
        service2.onApplicationReady();
        assertFalse(service2.isRegistered());
    }
}
