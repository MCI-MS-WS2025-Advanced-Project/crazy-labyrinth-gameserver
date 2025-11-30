package mci.dibse.crazylabyrinth.gameserver.idea.infrastructure.management.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import lombok.Data;
import mci.dibse.crazylabyrinth.gameserver.idea.infrastructure.management.dto.enums.ServerStatus;

/**
 * DTO representing a game server response from the management server.
 */
@Data
public class GameServerResponse {

    @JsonProperty("id")
    private String id;

    @JsonProperty("name")
    private String name;

    @JsonProperty("uri")
    private String uri;

    @JsonProperty("maxPlayers")
    private Integer maxPlayers;

    @JsonProperty("currentPlayerCount")
    private Integer currentPlayerCount;

    @JsonProperty("status")
    private ServerStatus status;

    @JsonProperty("lastSeen")
    private Instant lastSeen;
}
