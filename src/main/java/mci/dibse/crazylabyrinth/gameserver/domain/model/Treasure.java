package mci.dibse.crazylabyrinth.gameserver.domain.model;

/**
 * Immutable value object representing a treasure in the game.
 * <p>
 * This is a domain value object - it belongs in the domain layer as it represents
 * a fundamental concept in the game's domain model.
 * </p>
 * <p>
 * Using Java record to ensure immutability and proper value semantics.
 * </p>
 * @param id the unique identifier of the treasure
 * @param name the name of the treasure
 */
public record Treasure(int id, String name) {
    /**
     * Validates treasure properties.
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

