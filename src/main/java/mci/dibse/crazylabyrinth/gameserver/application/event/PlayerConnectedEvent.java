package mci.dibse.crazylabyrinth.gameserver.application.event;

import lombok.Getter;

/**
 * Event that is published when a player disconnects from the game.
 * This triggers notifications to all other players about the disconnection.
 */
@Getter
public class PlayerConnectedEvent extends ApplicationEvent {
    private final String newPlayerId;

    public PlayerConnectedEvent(String newPlayerId) {
        super();
        this.newPlayerId = newPlayerId;
    }
}

