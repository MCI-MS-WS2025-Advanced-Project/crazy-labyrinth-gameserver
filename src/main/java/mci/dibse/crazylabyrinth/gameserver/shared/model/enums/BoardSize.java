package mci.dibse.crazylabyrinth.gameserver.shared.model.enums;

/**
 * Immutable value object representing board dimensions.
 * Used in DTOs and commands.
 * @param rows Number of rows in the board
 * @param cols Number of columns in the board
 */
public record BoardSize(int rows, int cols) {
    /**
     * Default constructor with standard board size.
     */
    public BoardSize() {
        this(7, 7);
    }
}
