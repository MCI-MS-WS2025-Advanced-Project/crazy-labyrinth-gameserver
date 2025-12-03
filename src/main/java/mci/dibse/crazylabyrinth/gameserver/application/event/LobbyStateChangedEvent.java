package mci.dibse.crazylabyrinth.gameserver.application.event;

import mci.dibse.crazylabyrinth.gameserver.application.model.LobbyPlayer;

import java.util.List;

/**
 * Application event fired when the lobby state changes.
 * This is not a domain event because lobby management is an application concern.
 */
public class LobbyStateChangedEvent extends ApplicationEvent {

    private final List<LobbyPlayer> players;

    public LobbyStateChangedEvent(List<LobbyPlayer> players) {
        super();
        this.players = players;
    }

    public List<LobbyPlayer> getPlayers() {
        return players;
    }
}

