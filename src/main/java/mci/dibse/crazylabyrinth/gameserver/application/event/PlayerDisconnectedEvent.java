package mci.dibse.crazylabyrinth.gameserver.application.event;

import lombok.Getter;

/**
 * Event that is published when a player disconnects from the game.
 * This triggers notifications to all other players about the disconnection.
 */
@Getter
public class PlayerDisconnectedEvent extends ApplicationEvent {
    private final String playerId;

    public PlayerDisconnectedEvent(String playerId) {
        super();
        this.playerId = playerId;
    }
}

