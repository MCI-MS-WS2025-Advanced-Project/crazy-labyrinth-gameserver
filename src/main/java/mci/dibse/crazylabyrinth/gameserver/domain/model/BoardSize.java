package mci.dibse.crazylabyrinth.gameserver.domain.model;

/**
 * Immutable value object representing the dimensions of a Crazy Labyrinth game board.
 * @param rows the number of rows in the board
 * @param cols the number of columns in the board
 */
public record BoardSize(int rows, int cols) {

    public BoardSize {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("Board dimensions must be positive integers.");
        }
    }
}
