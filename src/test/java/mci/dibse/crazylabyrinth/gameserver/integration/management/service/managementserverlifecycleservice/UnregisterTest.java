package mci.dibse.crazylabyrinth.gameserver.integration.management.service.managementserverlifecycleservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.idea.infrastructure.management.client.ManagementServerClient;
import mci.dibse.crazylabyrinth.gameserver.idea.infrastructure.management.dto.GameServerResponse;
import mci.dibse.crazylabyrinth.gameserver.integration.management.service.ManagementServerLifecycleService;
import mci.dibse.crazylabyrinth.gameserver.service.GameService;
import mci.dibse.crazylabyrinth.gameserver.service.LobbyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for ManagementServerLifecycleService.unregister() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ManagementServerLifecycleService - Unregister")
class UnregisterTest {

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
    @DisplayName("Should successfully unregister when server is registered")
    void unregister_ServerRegistered_ShouldUnregisterSuccessfully() throws InterruptedException {
        // Arrange - first register the server
        when(client.isConfigured()).thenReturn(true);
        GameServerResponse response = new GameServerResponse();
        response.setId("server-123");
        when(client.registerServer(any())).thenReturn(response);
        lifecycleService.register();

        // Give heartbeat time to start
        Thread.sleep(100);

        when(client.unregisterServer("server-123")).thenReturn(true);

        // Act
        lifecycleService.unregister();

        // Assert
        verify(client).unregisterServer("server-123");
        assertFalse(lifecycleService.isRegistered());
        assertNull(lifecycleService.getRegisteredServerId());
    }

    @Test
    @DisplayName("Should do nothing when server is not registered")
    void unregister_ServerNotRegistered_ShouldNotCallClient() {
        // Act
        lifecycleService.unregister();

        // Assert
        verify(client, never()).unregisterServer(any());
        assertFalse(lifecycleService.isRegistered());
    }

    @Test
    @DisplayName("Should keep server ID when unregister fails")
    void unregister_UnregisterFails_ShouldKeepServerId() throws InterruptedException {
        // Arrange - first register the server
        when(client.isConfigured()).thenReturn(true);
        GameServerResponse response = new GameServerResponse();
        response.setId("server-456");
        when(client.registerServer(any())).thenReturn(response);
        lifecycleService.register();

        // Give heartbeat time to start
        Thread.sleep(100);

        when(client.unregisterServer("server-456")).thenReturn(false);

        // Act
        lifecycleService.unregister();

        // Assert
        verify(client).unregisterServer("server-456");
        assertTrue(lifecycleService.isRegistered());
        assertEquals("server-456", lifecycleService.getRegisteredServerId());
    }

    @Test
    @DisplayName("Should propagate client exception during unregister")
    void unregister_ClientThrowsException_ShouldPropagateException() throws InterruptedException {
        // Arrange - first register the server
        when(client.isConfigured()).thenReturn(true);
        GameServerResponse response = new GameServerResponse();
        response.setId("server-789");
        when(client.registerServer(any())).thenReturn(response);
        lifecycleService.register();

        // Give heartbeat time to start
        Thread.sleep(100);

        when(client.unregisterServer("server-789"))
                .thenThrow(new RuntimeException("Connection failed"));

        // Act & Assert - should throw
        assertThrows(RuntimeException.class, () -> lifecycleService.unregister());
        // Server ID should remain since unregister failed
        assertTrue(lifecycleService.isRegistered());
    }

    @Test
    @DisplayName("Should stop heartbeat even if unregister fails")
    void unregister_UnregisterFails_ShouldStopHeartbeat() throws InterruptedException {
        // Arrange - first register the server
        when(client.isConfigured()).thenReturn(true);
        GameServerResponse response = new GameServerResponse();
        response.setId("server-999");
        when(client.registerServer(any())).thenReturn(response);
        when(client.updateServer(any(), any())).thenReturn(true);
        lifecycleService.register();

        // Give heartbeat time to start
        Thread.sleep(100);

        when(client.unregisterServer("server-999")).thenReturn(false);

        // Act
        lifecycleService.unregister();

        // Wait to ensure heartbeat would have fired if still running
        Thread.sleep(200);

        // Assert - heartbeat should not be called after unregister
        // (Initial heartbeat may have been sent, but no more after unregister)
        verify(client, atMost(1)).updateServer(eq("server-999"), any());
    }

    @Test
    @DisplayName("Should be idempotent when called multiple times")
    void unregister_CalledMultipleTimes_ShouldBeIdempotent() throws InterruptedException {
        // Arrange - first register the server
        when(client.isConfigured()).thenReturn(true);
        GameServerResponse response = new GameServerResponse();
        response.setId("server-111");
        when(client.registerServer(any())).thenReturn(response);
        lifecycleService.register();

        // Give heartbeat time to start
        Thread.sleep(100);

        when(client.unregisterServer("server-111")).thenReturn(true);

        // Act
        lifecycleService.unregister();
        lifecycleService.unregister();
        lifecycleService.unregister();

        // Assert - should only unregister once
        verify(client, times(1)).unregisterServer("server-111");
    }
}
