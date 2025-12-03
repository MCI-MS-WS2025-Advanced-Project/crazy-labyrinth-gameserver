package mci.dibse.crazylabyrinth.gameserver.infrastructure.management.dto.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.RequiredArgsConstructor;

/**
 * Enumeration representing the lifecycle status of a game server.
 * <p>
 * Indicates whether the server is waiting for players, actively running a game,
 * or has finished a game. Used in management server communications.
 * </p>
 */
@RequiredArgsConstructor
public enum ServerStatus {
    /**
     * Server is in lobby phase, waiting for players to connect and start a game.
     */
    LOBBY("LOBBY"),

    /**
     * Server is actively running a game.
     */
    IN_GAME("IN_GAME"),

    /**
     * Game on the server has finished.
     */
    FINISHED("FINISHED");

    /**
     * The string value used for JSON serialization.
     */
    @JsonValue private final String value;

    /**
     * Returns the string value of this server status.
     * @return the status value
     */
    @Override
    public String toString() {
        return value;
    }
}
