package mci.dibse.crazylabyrinth.gameserver.idea.infrastructure.management.dto.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.RequiredArgsConstructor;

/**
 * Enum representing the current game server status.
 */
@RequiredArgsConstructor
public enum ServerStatus {
    LOBBY("LOBBY"),
    IN_GAME("IN_GAME"),
    FINISHED("FINISHED");

    @JsonValue private final String value;

    @Override
    public String toString() {
        return value;
    }
}
