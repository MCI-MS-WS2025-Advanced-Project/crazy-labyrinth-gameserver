package mci.dibse.crazylabyrinth.gameserver.model;

import lombok.Data;
import mci.dibse.crazylabyrinth.gameserver.model.enums.PlayerColor;

@Data
public class PlayerInfo {
    private String id;
    private String name;
    private PlayerColor color;
    private boolean isAdmin;
    private boolean isReady;
}
