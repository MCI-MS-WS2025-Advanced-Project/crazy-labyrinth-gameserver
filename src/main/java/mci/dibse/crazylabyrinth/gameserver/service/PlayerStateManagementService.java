package mci.dibse.crazylabyrinth.gameserver.service;

import java.util.List;
import mci.dibse.crazylabyrinth.gameserver.model.BoardSize;
import mci.dibse.crazylabyrinth.gameserver.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerInfo;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerState;
import mci.dibse.crazylabyrinth.gameserver.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.model.enums.Direction;

/**
 * Service responsible for managing all player state operations including initialization,
 * movement, treasure/bonus collection, and state queries. This service encapsulates all
 * domain logic related to player states.
 */
public interface PlayerStateManagementService {

    /**
     * Initialize player states from lobby players and distribute treasures.
     *
     * @param lobbyPlayers the list of players from the lobby
     * @param allTreasures the list of all treasures to distribute
     * @param boardSize the size of the game board
     * @return the list of initialized player states
     */
    List<PlayerState> initializePlayerStates(
            List<PlayerInfo> lobbyPlayers, List<Treasure> allTreasures, BoardSize boardSize);

    /**
     * Move a player to a new position.
     *
     * @param player the player state
     * @param newPosition the new position
     */
    void moveTo(PlayerState player, Coordinates newPosition);

    /**
     * Attempt to collect a treasure at the player's current position.
     *
     * @param player the player state
     * @param tile the tile at the current position
     * @return the next treasure to find, or null if no treasure was collected or no more treasures remain
     */
    Treasure collectTreasure(PlayerState player, Tile tile);

    /**
     * Attempt to collect a bonus at the player's current position.
     *
     * @param player the player state
     * @param tile the tile at the current position
     * @return the bonus type collected, or null if no bonus was collected
     */
    BonusType collectBonus(PlayerState player, Tile tile);

    /**
     * Use a bonus of the specified type.
     *
     * @param player the player state
     * @param bonusType the bonus type to use
     * @return true if the bonus was successfully used
     */
    boolean useBonus(PlayerState player, BonusType bonusType);

    /**
     * Check if the player has a specific bonus available.
     *
     * @param player the player state
     * @param bonusType the bonus type to check
     * @return true if the player has this bonus
     */
    boolean hasBonus(PlayerState player, BonusType bonusType);

    /**
     * Swap positions between two players.
     *
     * @param player1 the first player
     * @param player2 the second player
     */
    void swapPositionWith(PlayerState player1, PlayerState player2);

    /**
     * Check if the player has won (collected all treasures and returned home).
     *
     * @param player the player state
     * @return true if the player has won
     */
    boolean hasWon(PlayerState player);

    /**
     * Check if the player is at their home position.
     *
     * @param player the player state
     * @return true if player is at home
     */
    boolean isAtHome(PlayerState player);

    /**
     * Check if the player is at the specified position.
     *
     * @param player the player state
     * @param position the position to check
     * @return true if player is at this position
     */
    boolean isAtPosition(PlayerState player, Coordinates position);

    /**
     * Update a player's position after a push operation.
     *
     * @param player the player to update
     * @param affectedRowOrCol the row or column that was pushed
     * @param pushDirection the direction of the push
     * @param boardRows the number of rows in the board
     * @param boardCols the number of columns in the board
     */
    void updatePlayerPositionAfterPush(
            PlayerState player,
            int affectedRowOrCol,
            Direction pushDirection,
            int boardRows,
            int boardCols);
}
