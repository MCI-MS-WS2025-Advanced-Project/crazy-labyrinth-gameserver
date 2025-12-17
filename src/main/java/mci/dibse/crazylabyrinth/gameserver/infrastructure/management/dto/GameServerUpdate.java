package mci.dibse.crazylabyrinth.gameserver.infrastructure.management.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.management.dto.enums.ServerStatus;

/**
 * Data transfer object for updating game server status with the management server.
 * <p>
 * Sent as a periodic heartbeat to the management server to report current status
 * and player count. Allows the management server to track active servers.
 * Uses Lombok for automatic generation of constructors, getters, setters, and equals/hashCode.
 * </p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GameServerUpdate {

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
}
