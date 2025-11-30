package mci.dibse.crazylabyrinth.gameserver.idea.infrastructure.management.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import mci.dibse.crazylabyrinth.gameserver.idea.infrastructure.management.dto.enums.ServerStatus;

/**
 * DTO for updating game server status (heartbeat).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GameServerUpdate {

    @JsonProperty("currentPlayerCount")
    private Integer currentPlayerCount;

    @JsonProperty("status")
    private ServerStatus status;
}
