package mci.dibse.crazylabyrinth.gameserver.domain.model;

/**
 * Represents the size of the Crazy Labyrinth game board.
 * <p>
 * Immutable value object storing the number of rows and columns for board initialization and validation.
 * </p>
 * @param rows Number of rows in the board
 * @param cols Number of columns in the board
 */
public record BoardSize(int rows, int cols) {
}
