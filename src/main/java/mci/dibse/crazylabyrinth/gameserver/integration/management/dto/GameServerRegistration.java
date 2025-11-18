package mci.dibse.crazylabyrinth.gameserver.integration.management.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO for registering a game server with the management server.
 */
public class GameServerRegistration {

    @JsonProperty("name")
    private String name;

    @JsonProperty("uri")
    private String uri;

    @JsonProperty("maxPlayers")
    private Integer maxPlayers;

    public GameServerRegistration() {}

    public GameServerRegistration(String name, String uri, Integer maxPlayers) {
        this.name = name;
        this.uri = uri;
        this.maxPlayers = maxPlayers;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUri() {
        return uri;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }

    public Integer getMaxPlayers() {
        return maxPlayers;
    }

    public void setMaxPlayers(Integer maxPlayers) {
        this.maxPlayers = maxPlayers;
    }

    @Override
    public String toString() {
        return "GameServerRegistration{"
                + "name='"
                + name
                + '\''
                + ", uri='"
                + uri
                + '\''
                + ", maxPlayers="
                + maxPlayers
                + '}';
    }
}
