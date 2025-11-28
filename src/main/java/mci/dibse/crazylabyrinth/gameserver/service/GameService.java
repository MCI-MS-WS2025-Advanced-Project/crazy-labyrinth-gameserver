package mci.dibse.crazylabyrinth.gameserver.service;

import java.util.List;
import mci.dibse.crazylabyrinth.gameserver.model.BoardSize;
import mci.dibse.crazylabyrinth.gameserver.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.model.GameBoard;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerState;
import mci.dibse.crazylabyrinth.gameserver.model.enums.Direction;

/**
 * Service managing the game state and game logic.
 */
public interface GameService {

    /**
     * Start a new game with the specified settings.
     *
     * @param boardSize the board size
     * @param treasureCardCount the number of treasure cards
     * @param totalBonusCount the total number of bonuses
     * @param gameDurationInSeconds optional game duration
     */
    void startGame(
            BoardSize boardSize,
            int treasureCardCount,
            int totalBonusCount,
            Integer gameDurationInSeconds);

    /**
     * Handle a push tile action.
     *
     * @param playerId the player ID
     * @param rowOrColIndex the row or column index
     * @param direction the push direction
     * @param tileEntrances the entrances of the tile being pushed
     */
    void pushTile(
            String playerId, int rowOrColIndex, Direction direction, List<Direction> tileEntrances);

    /**
     * Handle a move pawn action.
     *
     * @param playerId the player ID
     * @param targetCoordinates the target coordinates
     */
    void movePawn(String playerId, Coordinates targetCoordinates);

    /**
     * Handle use beam bonus action.
     *
     * @param playerId the player ID
     * @param targetCoordinates the target coordinates
     */
    void useBeam(String playerId, Coordinates targetCoordinates);

    /**
     * Handle use swap bonus action.
     *
     * @param playerId the player ID
     * @param targetPlayerId the target player ID
     */
    void useSwap(String playerId, String targetPlayerId);

    /**
     * Handle use push fixed bonus action.
     *
     * @param playerId the player ID
     * @param rowOrColIndex the row or column index
     * @param direction the push direction
     * @param tileEntrances the entrances of the tile being pushed
     */
    void usePushFixed(
            String playerId, int rowOrColIndex, Direction direction, List<Direction> tileEntrances);

    /**
     * Handle use push twice bonus action.
     *
     * @param playerId the player ID
     */
    void usePushTwice(String playerId);

    /**
     * End the current game.
     */
    void endGame();

    /**
     * Check if a game is currently in progress.
     *
     * @return true if game is in progress
     */
    boolean isGameInProgress();

    /**
     * Get the current game board.
     *
     * @return the game board
     */
    GameBoard getGameBoard();

    /**
     * Get the current player states.
     *
     * @return the player states
     */
    List<PlayerState> getPlayerStates();

    /**
     * Get the current player ID.
     *
     * @return the current player ID
     */
    String getCurrentPlayerId();
}
