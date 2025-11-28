package mci.dibse.crazylabyrinth.gameserver.service;

import java.util.List;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerState;
import mci.dibse.crazylabyrinth.gameserver.model.TurnContext;

/**
 * Service for managing turn transitions and turn state.
 */
public interface TurnManagementService {

    /**
     * Initialize the turn context for the first player.
     *
     * @param firstPlayerId the ID of the first player
     * @param gameDurationInSeconds the game duration in seconds (can be null)
     */
    void initializeTurn(String firstPlayerId, Integer gameDurationInSeconds);

    /**
     * Start the next player's turn.
     *
     * @param playerStates the list of all player states
     * @param spareTile the current spare tile
     */
    void startNextTurn(
            List<PlayerState> playerStates,
            mci.dibse.crazylabyrinth.gameserver.model.Tile spareTile);

    /**
     * Get the current turn context.
     *
     * @return the current turn context
     */
    TurnContext getCurrentTurnContext();

    /**
     * Get the current player ID.
     *
     * @return the current player ID
     */
    String getCurrentPlayerId();

    /**
     * Reset the turn management state.
     */
    void reset();
}
