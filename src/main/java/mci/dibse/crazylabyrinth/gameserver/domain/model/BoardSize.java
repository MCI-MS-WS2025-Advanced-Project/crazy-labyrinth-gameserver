package mci.dibse.crazylabyrinth.gameserver.domain.model;

/**
 * Immutable value object representing the dimensions of a Crazy Labyrinth game board.
 * <p>
 * Specifies the number of rows and columns for board initialization and validation.
 * All board dimensions must be between 3 and 11 inclusive. The standard board size is 7x7.
 * Implemented as a Java record to ensure immutability and proper value semantics.
 * </p>
 * @param rows the number of rows in the board (minimum: 3, maximum: 11)
 * @param cols the number of columns in the board (minimum: 3, maximum: 11)
 */
public record BoardSize(int rows, int cols) {

    /**
     * Constructs a BoardSize with validation.
     * @throws IllegalArgumentException if dimensions are out of range
     */
    public BoardSize {
        if (rows < 3 || rows > 11) {
            throw new IllegalArgumentException("Rows must be between 3 and 11");
        }
        if (cols < 3 || cols > 11) {
            throw new IllegalArgumentException("Cols must be between 3 and 11");
        }
    }
}
