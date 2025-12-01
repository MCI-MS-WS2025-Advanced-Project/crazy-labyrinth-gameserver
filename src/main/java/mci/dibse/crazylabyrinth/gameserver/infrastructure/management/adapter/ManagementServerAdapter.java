package mci.dibse.crazylabyrinth.gameserver.infrastructure.management.adapter;

import mci.dibse.crazylabyrinth.gameserver.application.dto.model.ServerRegistrationInfo;
import mci.dibse.crazylabyrinth.gameserver.application.dto.model.ServerStatusInfo;
import mci.dibse.crazylabyrinth.gameserver.application.service.ManagementServerPort;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.management.client.ManagementServerClient;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.management.dto.GameServerRegistration;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.management.dto.GameServerResponse;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.management.dto.GameServerUpdate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Adapter that translates between internal application models and external management server DTOs.
 * <p>
 * This anti-corruption layer protects the application from changes in the external
 * management server API by providing a stable interface and handling all translations.
 * </p>
 * <p>
 * Addresses Issue #23: Missing Anti-Corruption Layer for External Systems
 * </p>
 */
@Component
public class ManagementServerAdapter implements ManagementServerPort {

    private static final Logger log = LoggerFactory.getLogger(ManagementServerAdapter.class);
    private static final int DEFAULT_MAX_PLAYERS = 4;

    private final ManagementServerClient client;

    /**
     * Constructs the adapter with the HTTP client.
     * @param client the management server HTTP client
     */
    public ManagementServerAdapter(ManagementServerClient client) {
        this.client = client;
    }

    @Override
    public String registerServer(ServerRegistrationInfo registrationInfo) {
        // Translate internal model to external DTO
        GameServerRegistration externalDto = new GameServerRegistration(
                registrationInfo.getName(),
                registrationInfo.getUri(),
                DEFAULT_MAX_PLAYERS
        );

        // Call external system
        GameServerResponse response = client.registerServer(externalDto);

        // Translate response back to internal model
        if (response != null && response.getId() != null) {
            log.info("Server registered with management server, ID: {}", response.getId());
            return response.getId();
        }

        log.warn("Failed to register server with management server");
        return null;
    }

    @Override
    public boolean updateServerStatus(String serverId, ServerStatusInfo statusInfo) {
        if (serverId == null) {
            log.debug("Server ID is null, skipping status update");
            return false;
        }

        // Translate internal model to external DTO
        // Determine external status enum based on internal game state
        mci.dibse.crazylabyrinth.gameserver.infrastructure.management.dto.enums.ServerStatus externalStatus =
                statusInfo.isGameInProgress() ?
                        mci.dibse.crazylabyrinth.gameserver.infrastructure.management.dto.enums.ServerStatus.IN_GAME :
                        mci.dibse.crazylabyrinth.gameserver.infrastructure.management.dto.enums.ServerStatus.LOBBY;

        GameServerUpdate externalDto = new GameServerUpdate(
                statusInfo.getConnectedPlayers(),
                externalStatus
        );

        // Call external system
        boolean success = client.updateServer(serverId, externalDto);

        if (success) {
            log.debug("Server status updated: {} players, status: {}",
                    statusInfo.getConnectedPlayers(), externalStatus);
        } else {
            log.warn("Failed to update server status");
        }

        return success;
    }

    @Override
    public boolean unregisterServer(String serverId) {
        if (serverId == null) {
            log.debug("Server ID is null, skipping unregistration");
            return false;
        }

        // Call external system
        boolean success = client.unregisterServer(serverId);

        if (success) {
            log.info("Server unregistered from management server");
        } else {
            log.warn("Failed to unregister server from management server");
        }

        return success;
    }

    @Override
    public boolean isAvailable() {
        return client.isConfigured();
    }
}

