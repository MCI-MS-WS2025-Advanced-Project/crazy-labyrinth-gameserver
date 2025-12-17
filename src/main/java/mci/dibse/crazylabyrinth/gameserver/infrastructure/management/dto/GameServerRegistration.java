package mci.dibse.crazylabyrinth.gameserver.infrastructure.management.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Data transfer object for registering a game server with the management server.
 * <p>
 * Contains the server's name, network URI, and maximum player capacity.
 * Sent to the management server during server startup to register and receive a server ID.
 * Uses Lombok for automatic generation of getters, setters, and equals/hashCode.
 * </p>
 */
@Data
public class GameServerRegistration {

    /**
     * The display name of the game server.
     */
    @JsonProperty("name")
    private String name;

    /**
     * The network URI where the game server is accessible.
     */
    @JsonProperty("uri")
    private String uri;

    /**
     * The maximum number of concurrent players supported by this server.
     */
    @JsonProperty("maxPlayers")
    private Integer maxPlayers;

    /**
     * Constructs a GameServerRegistration with the specified server information.
     * @param name the display name of the server
     * @param uri the network URI of the server
     * @param maxPlayers the maximum number of players
     */
    public GameServerRegistration(String name, String uri, Integer maxPlayers) {
        this.name = name;
        this.uri = uri;
        this.maxPlayers = maxPlayers;
    }
}
