package mci.dibse.crazylabyrinth.gameserver.message.event;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.model.enums.EventType;

@Data
@EqualsAndHashCode(callSuper = true)
public class ServerInfoEvent extends Event {
    private String serverTime;
    private String serverVersion;
    private String protocolVersion;
    private String motd;

    public ServerInfoEvent() {
        super(null);
    }

    public ServerInfoEvent(
            String serverTime, String serverVersion, String protocolVersion, String motd) {
        super(EventType.SERVER_INFO);
        this.serverTime = serverTime;
        this.serverVersion = serverVersion;
        this.protocolVersion = protocolVersion;
        this.motd = motd;
    }
}
