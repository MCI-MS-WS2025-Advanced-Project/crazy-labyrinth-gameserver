package mci.dibse.crazylabyrinth.gameserver.domain.model;

import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;

import java.util.Objects;

/**
 * Immutable value object representing a bonus item in the Crazy Labyrinth game.
 * <p>
 * A bonus is a special item that can be collected on tiles and used by players to gain advantages.
 * This class encapsulates the bonus's unique identifier and type. Immutability ensures that
 * bonus instances remain consistent and thread-safe throughout their lifecycle.
 * </p>
 */
public class Bonus {
    /**
     * The unique identifier for this bonus instance.
     */
    private final int id;

    /**
     * The type of bonus (BEAM, SWAP, PUSH_FIXED, or PUSH_TWICE).
     */
    private final BonusType type;

    /**
     * Constructs an immutable Bonus with the specified identifier and type.
     *
     * @param id   the unique identifier for this bonus
     * @param type the type of bonus
     * @throws NullPointerException if type is null
     */
    public Bonus(int id, BonusType type) {
        this.id = id;
        this.type = Objects.requireNonNull(type, "Bonus type cannot be null");
    }

    /**
     * Returns the unique identifier for this bonus.
     *
     * @return the bonus ID
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the type of this bonus.
     *
     * @return the bonus type
     */
    public BonusType getType() {
        return type;
    }

    /**
     * Compares this bonus with another object for equality.
     * Two bonuses are equal if they have the same ID and type.
     *
     * @param o the object to compare with
     * @return true if o is a Bonus with the same ID and type, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Bonus bonus = (Bonus) o;
        return id == bonus.id && type == bonus.type;
    }

    /**
     * Computes the hash code for this bonus based on its ID and type.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(id, type);
    }

    /**
     * Returns a string representation of this bonus.
     *
     * @return a string describing the bonus ID and type
     */
    @Override
    public String toString() {
        return "Bonus{id=" + id + ", type=" + type + '}';
    }
}
