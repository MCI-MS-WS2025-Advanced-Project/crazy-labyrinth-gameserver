package mci.dibse.crazylabyrinth.gameserver.presentation.dto.event;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.EventTypeDTO;

/**
 * Presentation event containing server information sent to newly connected clients.
 * <p>
 * Provides server metadata including version information and the message of the day.
 * Sent immediately after a player connects to inform them about the server.
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ServerInfoEventDTO extends EventDTO {
    /**
     * The current server time as an ISO instant string.
     */
    private String serverTime;

    /**
     * The game server version.
     */
    private String serverVersion;

    /**
     * The client-server protocol version.
     */
    private String protocolVersion;

    /**
     * The message of the day displayed to clients.
     */
    private String motd;

    /**
     * Constructs a ServerInfoEvent for deserialization.
     */
    public ServerInfoEventDTO() {
        super(EventTypeDTO.SERVER_INFO);
    }

    /**
     * Constructs a ServerInfoEvent with server information.
     * @param serverTime the current server time
     * @param serverVersion the server version
     * @param protocolVersion the protocol version
     * @param motd the message of the day
     */
    public ServerInfoEventDTO(
            String serverTime, String serverVersion, String protocolVersion, String motd) {
        super(EventTypeDTO.SERVER_INFO);
        this.serverTime = serverTime;
        this.serverVersion = serverVersion;
        this.protocolVersion = protocolVersion;
        this.motd = motd;
    }
}
