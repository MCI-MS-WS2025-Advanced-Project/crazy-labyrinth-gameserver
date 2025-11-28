package mci.dibse.crazylabyrinth.gameserver.service;

import java.util.List;
import mci.dibse.crazylabyrinth.gameserver.model.BoardSize;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerInfo;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerState;
import mci.dibse.crazylabyrinth.gameserver.model.Treasure;

/**
 * Service for initializing player states at the start of a game.
 */
public interface PlayerStateInitializationService {

    /**
     * Initialize player states from lobby players and distribute treasures.
     *
     * @param lobbyPlayers the list of players from the lobby
     * @param allTreasures the list of all treasures to distribute
     * @param boardSize the size of the game board
     * @return the list of initialized player states
     */
    List<PlayerState> initializePlayerStates(
        List<PlayerInfo> lobbyPlayers,
        List<Treasure> allTreasures,
        BoardSize boardSize
    );
}

