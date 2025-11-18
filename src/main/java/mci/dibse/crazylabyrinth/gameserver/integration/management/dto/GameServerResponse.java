package mci.dibse.crazylabyrinth.gameserver.integration.management.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import mci.dibse.crazylabyrinth.gameserver.integration.management.dto.enums.ServerStatus;

import java.time.Instant;

/**
 * DTO representing a game server response from the management server.
 */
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

    public GameServerResponse() {}

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public Integer getCurrentPlayerCount() {
        return currentPlayerCount;
    }

    public void setCurrentPlayerCount(Integer currentPlayerCount) {
        this.currentPlayerCount = currentPlayerCount;
    }

    public ServerStatus getStatus() {
        return status;
    }

    public void setStatus(ServerStatus status) {
        this.status = status;
    }

    public Instant getLastSeen() {
        return lastSeen;
    }

    public void setLastSeen(Instant lastSeen) {
        this.lastSeen = lastSeen;
    }

    @Override
    public String toString() {
        return "GameServerResponse{"
                + "id='"
                + id
                + '\''
                + ", name='"
                + name
                + '\''
                + ", uri='"
                + uri
                + '\''
                + ", maxPlayers="
                + maxPlayers
                + ", currentPlayerCount="
                + currentPlayerCount
                + ", status="
                + status
                + ", lastSeen="
                + lastSeen
                + '}';
    }
}

