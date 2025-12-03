package mci.dibse.crazylabyrinth.gameserver.application.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.PlayerColor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LobbyPlayer {
    private String id;
    private String name;
    private PlayerColor color;
    private boolean isAdmin;
    private boolean isReady;
    private boolean isAiControlled;
}
