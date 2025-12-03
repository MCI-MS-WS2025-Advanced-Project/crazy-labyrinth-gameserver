package mci.dibse.crazylabyrinth.gameserver.infrastructure.management.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import lombok.Data;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.management.dto.enums.ServerStatus;

/**
 * Data transfer object for a game server response from the management server.
 * <p>
 * Returned after successful server registration, containing the assigned server ID
 * and current server information including status and player count.
 * Uses Lombok for automatic generation of getters, setters, and equals/hashCode.
 * </p>
 */
@Data
public class GameServerResponse {

    /**
     * The unique identifier assigned to this server by the management server.
     */
    @JsonProperty("id")
    private String id;

    /**
     * The display name of the game server.
     */
    @JsonProperty("name")
    private String name;

    /**
     * The network URI where the game server is accessible.
     */
    @JsonProperty("uri")
    private String uri;

    /**
     * The maximum number of concurrent players supported by this server.
     */
    @JsonProperty("maxPlayers")
    private Integer maxPlayers;

    /**
     * The current number of players connected to this server.
     */
    @JsonProperty("currentPlayerCount")
    private Integer currentPlayerCount;

    /**
     * The current status of this server (LOBBY, IN_GAME, or FINISHED).
     */
    @JsonProperty("status")
    private ServerStatus status;

    /**
     * The timestamp of the last status update received from this server.
     */
    @JsonProperty("lastSeen")
    private Instant lastSeen;
}
