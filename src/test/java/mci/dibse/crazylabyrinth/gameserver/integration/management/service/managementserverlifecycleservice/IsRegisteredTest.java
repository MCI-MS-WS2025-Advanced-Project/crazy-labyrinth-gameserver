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
 * Tests for ManagementServerLifecycleService.isRegistered() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ManagementServerLifecycleService - Is Registered")
class IsRegisteredTest {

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
    @DisplayName("Should return false when server is not registered")
    void isRegistered_NotRegistered_ShouldReturnFalse() {
        // Act
        boolean result = lifecycleService.isRegistered();

        // Assert
        assertFalse(result);
    }

    @Test
    @DisplayName("Should return true when server is successfully registered")
    void isRegistered_AfterSuccessfulRegistration_ShouldReturnTrue() {
        // Arrange
        when(client.isConfigured()).thenReturn(true);
        GameServerResponse response = new GameServerResponse();
        response.setId("server-123");
        when(client.registerServer(any())).thenReturn(response);
        lifecycleService.register();

        // Act
        boolean result = lifecycleService.isRegistered();

        // Assert
        assertTrue(result);
    }

    @Test
    @DisplayName("Should return false after failed registration")
    void isRegistered_AfterFailedRegistration_ShouldReturnFalse() {
        // Arrange
        when(client.isConfigured()).thenReturn(true);
        when(client.registerServer(any())).thenReturn(null);
        lifecycleService.register();

        // Act
        boolean result = lifecycleService.isRegistered();

        // Assert
        assertFalse(result);
    }

    @Test
    @DisplayName("Should return false after successful unregistration")
    void isRegistered_AfterUnregistration_ShouldReturnFalse() throws InterruptedException {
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
        boolean result = lifecycleService.isRegistered();

        // Assert
        assertFalse(result);
    }

    @Test
    @DisplayName("Should return true after failed unregistration")
    void isRegistered_AfterFailedUnregistration_ShouldReturnTrue() throws InterruptedException {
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
        boolean result = lifecycleService.isRegistered();

        // Assert
        assertTrue(result);
    }

    @Test
    @DisplayName("Should maintain registration state across multiple checks")
    void isRegistered_MultipleCalls_ShouldReturnConsistentValue() {
        // Arrange
        when(client.isConfigured()).thenReturn(true);
        GameServerResponse response = new GameServerResponse();
        response.setId("server-999");
        when(client.registerServer(any())).thenReturn(response);
        lifecycleService.register();

        // Act & Assert
        assertTrue(lifecycleService.isRegistered());
        assertTrue(lifecycleService.isRegistered());
        assertTrue(lifecycleService.isRegistered());
    }

    @Test
    @DisplayName("Should transition from false to true after registration")
    void isRegistered_BeforeAndAfterRegistration_ShouldTransitionCorrectly() {
        // Before registration
        assertFalse(lifecycleService.isRegistered());

        // Arrange registration
        when(client.isConfigured()).thenReturn(true);
        GameServerResponse response = new GameServerResponse();
        response.setId("server-111");
        when(client.registerServer(any())).thenReturn(response);

        // Act
        lifecycleService.register();

        // After registration
        assertTrue(lifecycleService.isRegistered());
    }
}
