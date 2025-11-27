package mci.dibse.crazylabyrinth.gameserver.integration.management.dto.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Enum representing the current game server status.
 */
public enum ServerStatus {
    LOBBY("LOBBY"),
    IN_GAME("IN_GAME"),
    FINISHED("FINISHED");

    private final String value;

    ServerStatus(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return value;
    }
}

