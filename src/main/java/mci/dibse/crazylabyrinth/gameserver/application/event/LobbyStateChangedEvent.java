package mci.dibse.crazylabyrinth.gameserver.application.event;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;

import java.util.List;

/**
 * Application event published when the lobby state changes.
 * <p>
 * Published when players join or leave the lobby, or when their session state changes.
 * Contains the current list of players with their session state information.
 * </p>
 */
public class LobbyStateChangedEvent extends ApplicationEvent {

    /**
     * The updated list of players with current session state.
     */
    private final List<Player> players;

    /**
     * Constructs a LobbyStateChangedEvent with the updated player list.
     * @param players the list of players with their session state
     */
    public LobbyStateChangedEvent(List<Player> players) {
        super();
        this.players = players;
    }

    /**
     * Returns the updated list of players with their session state.
     * @return the list of players
     */
    public List<Player> getPlayers() {
        return players;
    }
}
