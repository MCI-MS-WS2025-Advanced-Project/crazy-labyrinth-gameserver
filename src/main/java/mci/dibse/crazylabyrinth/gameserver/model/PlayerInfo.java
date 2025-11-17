package mci.dibse.crazylabyrinth.gameserver.model;

import mci.dibse.crazylabyrinth.gameserver.model.enums.PlayerColor;
import java.util.Objects;

public class PlayerInfo {
    private String id;
    private String name;
    private PlayerColor color;
    private boolean isAdmin;
    private boolean isReady;

    public PlayerInfo() {
    }

    public PlayerInfo(String id, String name, PlayerColor color, boolean isAdmin, boolean isReady) {
        this.id = id;
        this.name = name;
        this.color = color;
        this.isAdmin = isAdmin;
        this.isReady = isReady;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public PlayerColor getColor() {
        return color;
    }

    public void setColor(PlayerColor color) {
        this.color = color;
    }

    public boolean isAdmin() {
        return isAdmin;
    }

    public void setAdmin(boolean admin) {
        isAdmin = admin;
    }

    public boolean isReady() {
        return isReady;
    }

    public void setReady(boolean ready) {
        isReady = ready;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PlayerInfo that = (PlayerInfo) o;
        return isAdmin == that.isAdmin &&
               isReady == that.isReady &&
               Objects.equals(id, that.id) &&
               Objects.equals(name, that.name) &&
               color == that.color;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, color, isAdmin, isReady);
    }

    @Override
    public String toString() {
        return "PlayerInfo{" +
               "id='" + id + '\'' +
               ", name='" + name + '\'' +
               ", color=" + color +
               ", isAdmin=" + isAdmin +
               ", isReady=" + isReady +
               '}';
    }
}

