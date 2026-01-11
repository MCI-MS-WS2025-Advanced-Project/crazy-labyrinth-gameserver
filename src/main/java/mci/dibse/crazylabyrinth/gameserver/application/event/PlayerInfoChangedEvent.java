package mci.dibse.crazylabyrinth.gameserver.application.event;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;

public class PlayerInfoChangedEvent extends ApplicationEvent {
    private final Player player;

    public PlayerInfoChangedEvent(Player player) {
        super();
        this.player = player;
    }

    public Player getPlayer() {
        return player;
    }
}