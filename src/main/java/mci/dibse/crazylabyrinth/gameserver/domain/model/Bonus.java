package mci.dibse.crazylabyrinth.gameserver.domain.model;

import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;

import java.util.Objects;

/**
 * Immutable value object representing a bonus in the Crazy Labyrinth game.
 * <p>
 * Stores the bonus identifier and type. Used for associating bonuses with tiles and players.
 * Immutability ensures bonus instances cannot be modified after creation.
 * </p>
 */
public class Bonus {
    /** Unique identifier for the bonus. */
    private final int id;
    /** The type of bonus (e.g., BEAM, SWAP, etc.). */
    private final BonusType type;

    /**
     * Constructs an immutable Bonus.
     * @param id the unique identifier for the bonus
     * @param type the type of bonus
     */
    public Bonus(int id, BonusType type) {
        this.id = id;
        this.type = Objects.requireNonNull(type, "Bonus type cannot be null");
    }

    /**
     * Gets the bonus identifier.
     * @return the bonus ID
     */
    public int getId() {
        return id;
    }

    /**
     * Gets the bonus type.
     * @return the bonus type
     */
    public BonusType getType() {
        return type;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Bonus bonus = (Bonus) o;
        return id == bonus.id && type == bonus.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, type);
    }

    @Override
    public String toString() {
        return "Bonus{id=" + id + ", type=" + type + '}';
    }
}
