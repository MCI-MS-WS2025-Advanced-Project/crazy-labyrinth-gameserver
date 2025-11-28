package mci.dibse.crazylabyrinth.gameserver.service;

import mci.dibse.crazylabyrinth.gameserver.model.GameBoard;
import mci.dibse.crazylabyrinth.gameserver.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.model.Treasure;
import java.util.List;

/**
 * Service responsible for initializing the game board with tiles, treasures, and bonuses.
 */
public interface BoardInitializationService {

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
}

