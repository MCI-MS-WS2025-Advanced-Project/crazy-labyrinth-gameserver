package mci.dibse.crazylabyrinth.gameserver.shared.model;

/**
 * Immutable value object representing coordinates on the game board.
 * <p>
 * Using Java record to ensure immutability and proper value semantics.
 * </p>
 * @param x the x-coordinate (column)
 * @param y the y-coordinate (row)
 */
public record Coordinates(int x, int y) {
}
