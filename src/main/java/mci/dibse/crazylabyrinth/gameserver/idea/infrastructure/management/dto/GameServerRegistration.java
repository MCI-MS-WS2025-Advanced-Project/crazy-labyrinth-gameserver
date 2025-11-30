package mci.dibse.crazylabyrinth.gameserver.idea.infrastructure.management.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * DTO for registering a game server with the management server.
 */
@Data
public class GameServerRegistration {

    @JsonProperty("name")
    private String name;

    @JsonProperty("uri")
    private String uri;

    @JsonProperty("maxPlayers")
    private Integer maxPlayers;

    public GameServerRegistration(String name, String uri, Integer maxPlayers) {
        this.name = name;
        this.uri = uri;
        this.maxPlayers = maxPlayers;
    }
}
