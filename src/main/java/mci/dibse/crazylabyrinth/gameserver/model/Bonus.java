package mci.dibse.crazylabyrinth.gameserver.model;

import mci.dibse.crazylabyrinth.gameserver.model.enums.BonusType;
import java.util.Objects;

public class Bonus {
    private int id;
    private BonusType type;

    public Bonus() {
    }

    public Bonus(int id, BonusType type) {
        this.id = id;
        this.type = type;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public BonusType getType() {
        return type;
    }

    public void setType(BonusType type) {
        this.type = type;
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
        return "Bonus{" +
               "id=" + id +
               ", type=" + type +
               '}';
    }
}

