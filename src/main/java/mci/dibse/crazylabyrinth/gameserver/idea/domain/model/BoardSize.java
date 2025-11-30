package mci.dibse.crazylabyrinth.gameserver.idea.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Represents the size of the Crazy Labyrinth game board.
 * <p>
 * Stores the number of rows and columns for board initialization and validation.
 * </p>
 */
@Data
@AllArgsConstructor
public class BoardSize {
    /** Number of rows in the board. */
    private int rows;
    /** Number of columns in the board. */
    private int cols;
}
