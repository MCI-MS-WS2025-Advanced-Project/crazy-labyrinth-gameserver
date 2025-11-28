package mci.dibse.crazylabyrinth.gameserver.service;

import java.util.List;
import mci.dibse.crazylabyrinth.gameserver.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.model.GameBoard;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerState;
import mci.dibse.crazylabyrinth.gameserver.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.model.enums.Direction;

/**
 * Service responsible for managing all game board operations including initialization,
 * tile manipulation, and board state queries. This service encapsulates all domain logic
 * related to the game board.
 */
public interface GameBoardManagementService {

    /**
     * Initialize a complete game board with tiles, treasures, bonuses, and a spare tile.
     *
     * @param rows the number of rows
     * @param cols the number of columns
     * @param treasureCardCount the number of treasures to place on the board
     * @param totalBonusCount the total number of bonuses to place on the board
     * @return the initialized game board with a spare tile
     */
    GameBoard initializeBoard(int rows, int cols, int treasureCardCount, int totalBonusCount);

    /**
     * Generate a list of treasures for the game.
     *
     * @param count the number of treasures to generate
     * @return list of treasures
     */
    List<Treasure> generateTreasures(int count);

    /**
     * Create a random tile with random entrances.
     *
     * @return a randomly configured tile
     */
    Tile createRandomTile();

    /**
     * Push a row or column of tiles in the specified direction.
     * This method handles the tile array manipulation and updates player positions.
     *
     * @param board the game board to modify
     * @param rowOrColIndex the row or column index to push
     * @param direction the direction to push
     * @param tileEntrances the entrances for the spare tile
     * @param playerStates the list of player states to update positions
     * @param playerStateManagementService the service to delegate player position updates
     * @return the new spare tile that was pushed out
     */
    Tile pushTile(
            GameBoard board,
            int rowOrColIndex,
            Direction direction,
            List<Direction> tileEntrances,
            List<PlayerState> playerStates,
            PlayerStateManagementService playerStateManagementService);

    /**
     * Collect all treasures from the game board tiles.
     *
     * @param board the game board
     * @return list of all treasures found on the board
     */
    List<Treasure> getAllTreasures(GameBoard board);

    /**
     * Get the tile at the specified coordinates.
     *
     * @param board the game board
     * @param coordinates the coordinates
     * @return the tile at the position
     */
    Tile getTileAt(GameBoard board, Coordinates coordinates);

    /**
     * Validate that a push operation targets a valid row or column.
     *
     * @param rowOrColIndex the row or column index
     * @param direction the push direction
     * @param boardRows number of rows in the board
     * @param boardCols number of columns in the board
     * @return true if the push target is valid
     */
    boolean isValidPushLocation(
            int rowOrColIndex, Direction direction, int boardRows, int boardCols);

    /**
     * Check if a position has a fixed tile (cannot be pushed).
     *
     * @param row the row index
     * @param col the column index
     * @return true if the position has a fixed tile
     */
    boolean isFixedTilePosition(int row, int col);
}
