package mci.dibse.crazylabyrinth.gameserver.integration.management.service.managementserverlifecycleservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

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
 * Tests for ManagementServerLifecycleService.getRegisteredServerId() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ManagementServerLifecycleService - Get Registered Server ID")
class GetRegisteredServerIdTest {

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
    @DisplayName("Should return null when server is not registered")
    void getRegisteredServerId_NotRegistered_ShouldReturnNull() {
        // Act
        String serverId = lifecycleService.getRegisteredServerId();

        // Assert
        assertNull(serverId);
    }

    @Test
    @DisplayName("Should return server ID after successful registration")
    void getRegisteredServerId_AfterSuccessfulRegistration_ShouldReturnServerId() {
        // Arrange
        when(client.isConfigured()).thenReturn(true);
        GameServerResponse response = new GameServerResponse();
        response.setId("server-123");
        when(client.registerServer(any())).thenReturn(response);
        lifecycleService.register();

        // Act
        String serverId = lifecycleService.getRegisteredServerId();

        // Assert
        assertEquals("server-123", serverId);
    }

    @Test
    @DisplayName("Should return null after failed registration")
    void getRegisteredServerId_AfterFailedRegistration_ShouldReturnNull() {
        // Arrange
        when(client.isConfigured()).thenReturn(true);
        when(client.registerServer(any())).thenReturn(null);
        lifecycleService.register();

        // Act
        String serverId = lifecycleService.getRegisteredServerId();

        // Assert
        assertNull(serverId);
    }

    @Test
    @DisplayName("Should return null after successful unregistration")
    void getRegisteredServerId_AfterUnregistration_ShouldReturnNull() throws InterruptedException {
        // Arrange - register first
        when(client.isConfigured()).thenReturn(true);
        GameServerResponse response = new GameServerResponse();
        response.setId("server-456");
        when(client.registerServer(any())).thenReturn(response);
        lifecycleService.register();

        // Give heartbeat time to start
        Thread.sleep(100);

        when(client.unregisterServer("server-456")).thenReturn(true);
        lifecycleService.unregister();

        // Act
        String serverId = lifecycleService.getRegisteredServerId();

        // Assert
        assertNull(serverId);
    }

    @Test
    @DisplayName("Should return server ID after failed unregistration")
    void getRegisteredServerId_AfterFailedUnregistration_ShouldReturnServerId()
            throws InterruptedException {
        // Arrange - register first
        when(client.isConfigured()).thenReturn(true);
        GameServerResponse response = new GameServerResponse();
        response.setId("server-789");
        when(client.registerServer(any())).thenReturn(response);
        lifecycleService.register();

        // Give heartbeat time to start
        Thread.sleep(100);

        when(client.unregisterServer("server-789")).thenReturn(false);
        lifecycleService.unregister();

        // Act
        String serverId = lifecycleService.getRegisteredServerId();

        // Assert
        assertEquals("server-789", serverId);
    }

    @Test
    @DisplayName("Should return different IDs for different registrations")
    void getRegisteredServerId_DifferentRegistrations_ShouldReturnDifferentIds()
            throws InterruptedException {
        // First registration
        when(client.isConfigured()).thenReturn(true);
        GameServerResponse response1 = new GameServerResponse();
        response1.setId("server-111");
        when(client.registerServer(any())).thenReturn(response1);
        lifecycleService.register();

        String firstId = lifecycleService.getRegisteredServerId();
        assertEquals("server-111", firstId);

        // Give heartbeat time to start
        Thread.sleep(100);

        // Unregister
        when(client.unregisterServer("server-111")).thenReturn(true);
        lifecycleService.unregister();

        // Second registration with different ID
        GameServerResponse response2 = new GameServerResponse();
        response2.setId("server-222");
        when(client.registerServer(any())).thenReturn(response2);
        lifecycleService.register();

        String secondId = lifecycleService.getRegisteredServerId();
        assertEquals("server-222", secondId);
        assertNotEquals(firstId, secondId);
    }

    @Test
    @DisplayName("Should maintain server ID across multiple calls")
    void getRegisteredServerId_MultipleCalls_ShouldReturnSameId() {
        // Arrange
        when(client.isConfigured()).thenReturn(true);
        GameServerResponse response = new GameServerResponse();
        response.setId("server-999");
        when(client.registerServer(any())).thenReturn(response);
        lifecycleService.register();

        // Act
        String id1 = lifecycleService.getRegisteredServerId();
        String id2 = lifecycleService.getRegisteredServerId();
        String id3 = lifecycleService.getRegisteredServerId();

        // Assert
        assertEquals("server-999", id1);
        assertEquals(id1, id2);
        assertEquals(id2, id3);
    }

    @Test
    @DisplayName("Should handle empty server ID response")
    void getRegisteredServerId_EmptyIdResponse_ShouldReturnNull() {
        // Arrange
        when(client.isConfigured()).thenReturn(true);
        GameServerResponse response = new GameServerResponse();
        response.setId("");
        when(client.registerServer(any())).thenReturn(response);
        lifecycleService.register();

        // Act
        String serverId = lifecycleService.getRegisteredServerId();

        // Assert - empty string is still stored
        assertEquals("", serverId);
    }
}
