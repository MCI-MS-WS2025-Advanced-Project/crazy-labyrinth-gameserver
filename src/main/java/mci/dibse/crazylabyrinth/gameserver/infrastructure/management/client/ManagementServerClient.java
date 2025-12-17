package mci.dibse.crazylabyrinth.gameserver.infrastructure.management.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.management.dto.GameServerRegistration;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.management.dto.GameServerResponse;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.management.dto.GameServerUpdate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * HTTP client for communicating with the Management Server API.
 * <p>
 * Provides methods for server registration, heartbeat updates, and deregistration.
 * Handles all HTTP communication with the central management server for coordinating
 * multiple game server instances.
 * </p>
 */
@Component
public class ManagementServerClient {

    /**
     * Logger for client operations, errors, and HTTP interactions.
     */
    private static final Logger log = LoggerFactory.getLogger(ManagementServerClient.class);

    /**
     * Base URL of the management server API.
     */
    private final String managementServerUrl;

    /**
     * HTTP client for making REST API requests to the management server.
     */
    private final HttpClient httpClient;

    /**
     * ObjectMapper for JSON serialization and deserialization of API requests/responses.
     */
    private final ObjectMapper objectMapper;

    /**
     * Timeout duration for HTTP requests to the management server.
     */
    private final Duration requestTimeout;

    /**
     * Constructs a ManagementServerClient with configuration and dependencies.
     *
     * @param managementServerUrl base URL of the management server API
     * @param timeoutMillis request timeout in milliseconds
     * @param objectMapper ObjectMapper for JSON processing
     */
    public ManagementServerClient(
            @Value("${management.server.url}") String managementServerUrl,
            @Value("${management.server.request.timeout.milliseconds}") long timeoutMillis,
            ObjectMapper objectMapper) {
        this.managementServerUrl = managementServerUrl;
        this.objectMapper = objectMapper;
        this.requestTimeout = Duration.ofMillis(timeoutMillis);
        this.httpClient =
                HttpClient.newBuilder()
                        .connectTimeout(requestTimeout)
                        .followRedirects(HttpClient.Redirect.NORMAL)
                        .build();
    }

    /**
     * Registers a new game server with the management server.
     *
     * @param registration The registration data
     * @return The server response with assigned ID, or null if registration failed
     */
    public GameServerResponse registerServer(GameServerRegistration registration) {
        if (!isConfigured()) {
            log.debug("Management server not configured, skipping registration");
            return null;
        }

        try {
            String jsonBody = objectMapper.writeValueAsString(registration);
            HttpRequest request =
                    HttpRequest.newBuilder()
                            .uri(URI.create(managementServerUrl + "/servers"))
                            .timeout(requestTimeout)
                            .header("Content-Type", "application/json")
                            .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                            .build();

            log.info("Registering server with management server: {}", registration);
            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 201) {
                GameServerResponse serverResponse =
                        objectMapper.readValue(response.body(), GameServerResponse.class);
                log.info("Successfully registered server with ID: {}", serverResponse.getId());
                return serverResponse;
            } else {
                log.warn(
                        "Failed to register server. Status: {}, Body: {}",
                        response.statusCode(),
                        response.body());
                return null;
            }
        } catch (ConnectException e) {
            log.warn("Cannot register: Management server unreachable ({})", e.getMessage());
            return null;
        } catch (IOException | InterruptedException e) {
            log.warn("Error registering server: {}", e.toString());
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            return null;
        }
    }

    /**
     * Sends a heartbeat update to the management server.
     *
     * @param serverId The server ID
     * @param update The update data
     * @return true if update was successful, false otherwise
     */
    public boolean updateServer(String serverId, GameServerUpdate update) {
        if (!isConfigured()) {
            log.debug("Management server not configured, skipping update");
            return false;
        }

        if (serverId == null || serverId.trim().isEmpty()) {
            log.warn("Cannot update server: serverId is null or empty");
            return false;
        }

        try {
            String jsonBody = objectMapper.writeValueAsString(update);
            HttpRequest request =
                    HttpRequest.newBuilder()
                            .uri(URI.create(managementServerUrl + "/servers/" + serverId))
                            .timeout(requestTimeout)
                            .header("Content-Type", "application/json")
                            .PUT(HttpRequest.BodyPublishers.ofString(jsonBody))
                            .build();

            log.debug("Updating server status: serverId={}, update={}", serverId, update);
            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                log.debug("Successfully updated server status");
                return true;
            } else {
                log.warn("Heartbeat rejected. Status: {}", response.statusCode());
                return false;
            }

        } catch (ConnectException e) {
            log.warn("Heartbeat failed: Management server unreachable");
            return false;
        } catch (IOException | InterruptedException e) {
            log.warn("Heartbeat failed: {}", e.toString());
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            return false;
        }
    }

    /**
     * Unregisters a game server from the management server.
     *
     * @param serverId The server ID
     * @return true if unregistration was successful, false otherwise
     */
    public boolean unregisterServer(String serverId) {
        if (!isConfigured()) {
            log.debug("Management server not configured, skipping unregistration");
            return false;
        }

        if (serverId == null || serverId.trim().isEmpty()) {
            log.warn("Cannot unregister server: serverId is null or empty");
            return false;
        }

        try {
            HttpRequest request =
                    HttpRequest.newBuilder()
                            .uri(URI.create(managementServerUrl + "/servers/" + serverId))
                            .timeout(requestTimeout)
                            .DELETE()
                            .build();

            log.info("Unregistering server with ID: {}", serverId);
            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 204) {
                log.info("Successfully unregistered server");
                return true;
            } else {
                log.warn(
                        "Failed to unregister server. Status: {}, Body: {}",
                        response.statusCode(),
                        response.body());
                return false;
            }
        } catch (Exception e) {
            log.warn("Unregister failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Checks if the management server is configured.
     *
     * @return true if configured, false otherwise
     */
    public boolean isConfigured() {
        return managementServerUrl != null && !managementServerUrl.trim().isEmpty();
    }
}