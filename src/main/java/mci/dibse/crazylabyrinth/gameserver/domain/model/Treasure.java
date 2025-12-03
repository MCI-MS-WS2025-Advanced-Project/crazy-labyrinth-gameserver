package mci.dibse.crazylabyrinth.gameserver.domain.model;

/**
 * Immutable value object representing a treasure in the Crazy Labyrinth game.
 * <p>
 * A treasure is a collectible item that players must find and bring back to their home position.
 * Treasures form a deck that each player must complete in order to achieve victory.
 * This is implemented as a Java record to ensure immutability and proper value semantics.
 * </p>
 * @param id the unique identifier of this treasure
 * @param name the descriptive name of this treasure
 */
public record Treasure(int id, String name) {
    /**
     * Constructs a Treasure with validation of its properties.
     * <p>
     * Ensures the ID is positive and the name is not empty.
     * </p>
     * @throws IllegalArgumentException if ID is not positive or name is null/empty
     */
    public Treasure {
        if (id <= 0) {
            throw new IllegalArgumentException("Treasure id must be positive");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Treasure name cannot be null or empty");
        }
    }
}

