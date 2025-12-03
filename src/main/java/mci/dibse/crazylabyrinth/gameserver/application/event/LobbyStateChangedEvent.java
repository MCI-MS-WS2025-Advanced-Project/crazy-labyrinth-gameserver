package mci.dibse.crazylabyrinth.gameserver.application.event;

import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerWithSessionState;

import java.util.List;

/**
 * Application event fired when the lobby state changes.
 * This is not a domain event because lobby management is an application concern.
 * <p>
 * Phase 5 Refactoring: Uses EnrichedPlayer to combine domain state with session state.
 * Application layer enriches players to keep infrastructure free from application service dependencies.
 * </p>
 */
public class LobbyStateChangedEvent extends ApplicationEvent {

    private final List<PlayerWithSessionState> players;

    public LobbyStateChangedEvent(List<PlayerWithSessionState> players) {
        super();
        this.players = players;
    }

    public List<PlayerWithSessionState> getPlayers() {
        return players;
    }
}

