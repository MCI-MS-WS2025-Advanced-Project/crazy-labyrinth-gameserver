package mci.dibse.crazylabyrinth.gameserver.application.dto.game;

/**
 * Data Transfer Object representing a treasure card.
 * Used as a boundary between application and infrastructure layers.
 * <p>
 * This DTO prevents infrastructure layer from depending on domain Treasure model.
 * </p>
 */
public class Treasure {

    private int id;
    private String name;

    public Treasure() {
    }

    public Treasure(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}

