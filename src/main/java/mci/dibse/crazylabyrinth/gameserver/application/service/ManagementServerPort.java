package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.dto.model.ServerRegistrationInfo;
import mci.dibse.crazylabyrinth.gameserver.application.dto.model.ServerStatusInfo;

/**
 * Port interface for management server operations.
 * <p>
 * Defines the contract for external management server communication without
 * exposing infrastructure details. This creates an anti-corruption layer that
 * protects the application from changes in external system APIs.
 * </p>
 * <p>
 * Addresses Issue #23: Missing Anti-Corruption Layer for External Systems
 * </p>
 */
public interface ManagementServerPort {

    /**
     * Registers this server with the management server.
     * @param registrationInfo internal model with registration data
     * @return server ID assigned by management server, or null if registration failed
     */
    String registerServer(ServerRegistrationInfo registrationInfo);

    /**
     * Sends a heartbeat/status update to the management server.
     * @param serverId the server ID assigned during registration
     * @param statusInfo internal model with status information
     * @return true if update was successful, false otherwise
     */
    boolean updateServerStatus(String serverId, ServerStatusInfo statusInfo);

    /**
     * Unregisters this server from the management server.
     * @param serverId the server ID assigned during registration
     * @return true if unregistration was successful, false otherwise
     */
    boolean unregisterServer(String serverId);

    /**
     * Checks if the management server is configured and available.
     * @return true if management server is configured, false otherwise
     */
    boolean isAvailable();
}

