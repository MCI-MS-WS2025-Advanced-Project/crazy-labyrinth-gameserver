package mci.dibse.crazylabyrinth.gameserver.domain.model.enums;

/**
 * Enumeration representing the four cardinal directions for movement and shifting on the game board.
 * <p>
 * These directions are used for player movement, tile entrances/exits, and board shift operations.
 * </p>
 */
public enum Direction {

    /**
     * Upward direction (toward decreasing row index).
     */
    UP,

    /**
     * Downward direction (toward increasing row index).
     */
    DOWN,

    /**
     * Leftward direction (toward decreasing column index).
     */
    LEFT,

    /**
     * Rightward direction (toward increasing column index).
     */
    RIGHT
}
