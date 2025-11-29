package mci.dibse.crazylabyrinth.gameserver.idea.shared.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.PlayerColor;

@Data
@AllArgsConstructor
public class PlayerInfo {
    private String id;
    private String name;
    private PlayerColor color;
    private boolean isAdmin;
    private boolean isReady;
}
