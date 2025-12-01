package mci.dibse.crazylabyrinth.gameserver.shared.model;

/**
 * Immutable value object representing a treasure in the game.
 * <p>
 * Using Java record to ensure immutability and proper value semantics.
 * </p>
 * @param id the unique identifier of the treasure
 * @param name the name of the treasure
 */
public record Treasure(int id, String name) {
}
