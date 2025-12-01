package mci.dibse.crazylabyrinth.gameserver.application.dto.model;

/**
 * Internal model for server registration information.
 * <p>
 * This is the application layer's representation of server registration data,
 * independent of external system DTOs. Part of the anti-corruption layer.
 * </p>
 * <p>
 * Addresses Issue #23: Missing Anti-Corruption Layer for External Systems
 * </p>
 */
public class ServerRegistrationInfo {

    private final String name;
    private final String version;
    private final String protocolVersion;
    private final String motd;
    private final String uri;

    /**
     * Creates server registration information.
     * @param name the server name
     * @param version the server version
     * @param protocolVersion the protocol version
     * @param motd the message of the day
     * @param uri the WebSocket URI for clients to connect
     */
    public ServerRegistrationInfo(String name, String version, String protocolVersion, String motd, String uri) {
        this.name = name;
        this.version = version;
        this.protocolVersion = protocolVersion;
        this.motd = motd;
        this.uri = uri;
    }

    public String getName() {
        return name;
    }

    public String getVersion() {
        return version;
    }

    public String getProtocolVersion() {
        return protocolVersion;
    }

    public String getMotd() {
        return motd;
    }

    public String getUri() {
        return uri;
    }
}

