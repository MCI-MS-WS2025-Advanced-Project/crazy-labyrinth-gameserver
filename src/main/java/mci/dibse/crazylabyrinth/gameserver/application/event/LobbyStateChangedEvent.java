package mci.dibse.crazylabyrinth.gameserver.application.event;

import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerInfo;

import java.util.List;

/**
 * Application event fired when the lobby state changes.
 * This is not a domain event because lobby management is an application concern.
 */
public class LobbyStateChangedEvent extends ApplicationEvent {

    private final List<PlayerInfo> players;

    public LobbyStateChangedEvent(List<PlayerInfo> players) {
        super();
        this.players = players;
    }

    public List<PlayerInfo> getPlayers() {
        return players;
    }
}

