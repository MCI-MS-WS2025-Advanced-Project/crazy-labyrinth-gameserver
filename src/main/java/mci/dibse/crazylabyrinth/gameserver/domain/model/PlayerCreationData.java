package mci.dibse.crazylabyrinth.gameserver.domain.model;

import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.PlayerColor;

/**
 * Value object containing the data needed to create a Player entity.
 * <p>
 * This is a pure domain value object that replaces the application-layer PlayerInfo
 * in domain operations, ensuring the domain layer has no dependencies on the application layer.
 * </p>
 * <p>
 * Addresses: Domain should not depend on Application layer (DDD violation)
 * </p>
 */
public record PlayerCreationData(
    String id,
    String name,
    PlayerColor color,
    boolean isAdmin,
    boolean isReady
) {
    public PlayerCreationData {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Player ID cannot be null or blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Player name cannot be null or blank");
        }
        if (color == null) {
            throw new IllegalArgumentException("Player color cannot be null");
        }
    }
}

