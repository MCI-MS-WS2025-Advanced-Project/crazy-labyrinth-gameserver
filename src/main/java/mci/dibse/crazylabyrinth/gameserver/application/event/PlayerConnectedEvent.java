package mci.dibse.crazylabyrinth.gameserver.application.event;

import lombok.Getter;

/**
 * Application event published when a player connects to the game server.
 * <p>
 * Triggers notification to the newly connected player and triggers infrastructure
 * setup for their session such as sending server information.
 * </p>
 */
@Getter
public class PlayerConnectedEvent extends ApplicationEvent {

    /**
     * The ID of the newly connected player.
     */
    private final String newPlayerId;
    private final String identifierToken;

    /**
     * Constructs a PlayerConnectedEvent for the newly connected player.
     * @param newPlayerId the ID of the player who just connected
     */
    public PlayerConnectedEvent(String newPlayerId, String identifierToken) {
        super();
        this.newPlayerId = newPlayerId;
        this.identifierToken = identifierToken;
    }
}
