package mci.dibse.crazylabyrinth.gameserver.infrastructure.management.client;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.management.dto.GameServerRegistration;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.management.dto.GameServerUpdate;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.management.dto.enums.ServerStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for ManagementServerClient
 * Verifies configuration checking and basic error handling
 * Maps to test cases: UT-MGMT-CLIENT-01 through UT-MGMT-CLIENT-08
 *
 * Note: Full HTTP communication testing requires integration tests.
 * These unit tests focus on configuration validation and edge cases.
 */
@DisplayName("ManagementServerClient Tests")
class ManagementServerClientTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Nested
    @DisplayName("Configuration Checking")
    class ConfigurationChecking {

        /**
         * UT-MGMT-CLIENT-01: Returns true when configured with valid URL
         */
        @Test
        @DisplayName("UT-MGMT-CLIENT-01: Is configured with valid URL")
        void testIsConfiguredWithValidUrl() {
            // GIVEN: Client with valid URL
            ManagementServerClient client = new ManagementServerClient(
                    "http://localhost:8080",
                    5000,
                    objectMapper
            );

            // WHEN: Checking if configured
            boolean isConfigured = client.isConfigured();

            // THEN: Returns true
            assertTrue(isConfigured);
        }

        /**
         * UT-MGMT-CLIENT-02: Returns false when URL is null
         */
        @Test
        @DisplayName("UT-MGMT-CLIENT-02: Not configured with null URL")
        void testIsNotConfiguredWithNullUrl() {
            // GIVEN: Client with null URL
            ManagementServerClient client = new ManagementServerClient(
                    null,
                    5000,
                    objectMapper
            );

            // WHEN: Checking if configured
            boolean isConfigured = client.isConfigured();

            // THEN: Returns false
            assertFalse(isConfigured);
        }

        /**
         * UT-MGMT-CLIENT-03: Returns false when URL is empty
         */
        @Test
        @DisplayName("UT-MGMT-CLIENT-03: Not configured with empty URL")
        void testIsNotConfiguredWithEmptyUrl() {
            // GIVEN: Client with empty URL
            ManagementServerClient client = new ManagementServerClient(
                    "",
                    5000,
                    objectMapper
            );

            // WHEN: Checking if configured
            boolean isConfigured = client.isConfigured();

            // THEN: Returns false
            assertFalse(isConfigured);
        }

        /**
         * UT-MGMT-CLIENT-04: Returns false when URL is whitespace
         */
        @Test
        @DisplayName("UT-MGMT-CLIENT-04: Not configured with whitespace URL")
        void testIsNotConfiguredWithWhitespaceUrl() {
            // GIVEN: Client with whitespace URL
            ManagementServerClient client = new ManagementServerClient(
                    "   ",
                    5000,
                    objectMapper
            );

            // WHEN: Checking if configured
            boolean isConfigured = client.isConfigured();

            // THEN: Returns false
            assertFalse(isConfigured);
        }
    }

    @Nested
    @DisplayName("Registration Handling")
    class RegistrationHandling {

        /**
         * UT-MGMT-CLIENT-05: Returns null when not configured
         */
        @Test
        @DisplayName("UT-MGMT-CLIENT-05: Register returns null when not configured")
        void testRegisterReturnsNullWhenNotConfigured() {
            // GIVEN: Unconfigured client
            ManagementServerClient client = new ManagementServerClient(
                    null,
                    5000,
                    objectMapper
            );

            GameServerRegistration registration = new GameServerRegistration(
                    "test-server",
                    "ws://localhost:9000",
                    4
            );

            // WHEN: Attempting to register
            var response = client.registerServer(registration);

            // THEN: Returns null
            assertNull(response);
        }
    }

    @Nested
    @DisplayName("Update Handling")
    class UpdateHandling {

        /**
         * UT-MGMT-CLIENT-06: Returns false when not configured
         */
        @Test
        @DisplayName("UT-MGMT-CLIENT-06: Update returns false when not configured")
        void testUpdateReturnsFalseWhenNotConfigured() {
            // GIVEN: Unconfigured client
            ManagementServerClient client = new ManagementServerClient(
                    null,
                    5000,
                    objectMapper
            );

            GameServerUpdate update = new GameServerUpdate(
                    2,
                    ServerStatus.LOBBY
            );

            // WHEN: Attempting to update
            boolean result = client.updateServer("server-id", update);

            // THEN: Returns false
            assertFalse(result);
        }

        /**
         * UT-MGMT-CLIENT-07: Returns false when server ID is null
         */
        @Test
        @DisplayName("UT-MGMT-CLIENT-07: Update returns false for null server ID")
        void testUpdateReturnsFalseForNullServerId() {
            // GIVEN: Configured client with null server ID
            ManagementServerClient client = new ManagementServerClient(
                    "http://localhost:8080",
                    5000,
                    objectMapper
            );

            GameServerUpdate update = new GameServerUpdate(
                    2,
                    ServerStatus.LOBBY
            );

            // WHEN: Attempting to update with null server ID
            boolean result = client.updateServer(null, update);

            // THEN: Returns false
            assertFalse(result);
        }

        /**
         * Verifies update returns false when server ID is empty
         */
        @Test
        @DisplayName("Update returns false for empty server ID")
        void testUpdateReturnsFalseForEmptyServerId() {
            // GIVEN: Configured client with empty server ID
            ManagementServerClient client = new ManagementServerClient(
                    "http://localhost:8080",
                    5000,
                    objectMapper
            );

            GameServerUpdate update = new GameServerUpdate(
                    2,
                    ServerStatus.LOBBY
            );

            // WHEN: Attempting to update with empty server ID
            boolean result = client.updateServer("", update);

            // THEN: Returns false
            assertFalse(result);
        }
    }

    @Nested
    @DisplayName("Unregistration Handling")
    class UnregistrationHandling {

        /**
         * UT-MGMT-CLIENT-08: Returns false when not configured
         */
        @Test
        @DisplayName("UT-MGMT-CLIENT-08: Unregister returns false when not configured")
        void testUnregisterReturnsFalseWhenNotConfigured() {
            // GIVEN: Unconfigured client
            ManagementServerClient client = new ManagementServerClient(
                    null,
                    5000,
                    objectMapper
            );

            // WHEN: Attempting to unregister
            boolean result = client.unregisterServer("server-id");

            // THEN: Returns false
            assertFalse(result);
        }

        /**
         * Verifies unregister returns false when server ID is null
         */
        @Test
        @DisplayName("Unregister returns false for null server ID")
        void testUnregisterReturnsFalseForNullServerId() {
            // GIVEN: Configured client with null server ID
            ManagementServerClient client = new ManagementServerClient(
                    "http://localhost:8080",
                    5000,
                    objectMapper
            );

            // WHEN: Attempting to unregister with null server ID
            boolean result = client.unregisterServer(null);

            // THEN: Returns false
            assertFalse(result);
        }

        /**
         * Verifies unregister returns false when server ID is empty
         */
        @Test
        @DisplayName("Unregister returns false for empty server ID")
        void testUnregisterReturnsFalseForEmptyServerId() {
            // GIVEN: Configured client with empty server ID
            ManagementServerClient client = new ManagementServerClient(
                    "http://localhost:8080",
                    5000,
                    objectMapper
            );

            // WHEN: Attempting to unregister with empty server ID
            boolean result = client.unregisterServer("  ");

            // THEN: Returns false
            assertFalse(result);
        }
    }
}
