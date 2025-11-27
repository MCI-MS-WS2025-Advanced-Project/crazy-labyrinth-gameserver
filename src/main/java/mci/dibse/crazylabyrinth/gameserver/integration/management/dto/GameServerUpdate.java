package mci.dibse.crazylabyrinth.gameserver.integration.management.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import mci.dibse.crazylabyrinth.gameserver.integration.management.dto.enums.ServerStatus;

/**
 * DTO for updating game server status (heartbeat).
 */
public class GameServerUpdate {

    @JsonProperty("currentPlayerCount")
    private Integer currentPlayerCount;

    @JsonProperty("status")
    private ServerStatus status;

    public GameServerUpdate() {}

    public GameServerUpdate(Integer currentPlayerCount, ServerStatus status) {
        this.currentPlayerCount = currentPlayerCount;
        this.status = status;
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

    @Override
    public String toString() {
        return "GameServerUpdate{"
                + "currentPlayerCount="
                + currentPlayerCount
                + ", status="
                + status
                + '}';
    }
}

