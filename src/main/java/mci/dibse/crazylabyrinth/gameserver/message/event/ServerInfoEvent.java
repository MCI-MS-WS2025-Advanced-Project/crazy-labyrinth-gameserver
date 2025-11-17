package mci.dibse.crazylabyrinth.gameserver.message.event;

import mci.dibse.crazylabyrinth.gameserver.model.enums.EventType;
import java.util.Objects;

public class ServerInfoEvent extends Event {
    private String serverTime;
    private String serverVersion;
    private String protocolVersion;
    private String motd;

    public ServerInfoEvent() {
        super(null);
    }

    public ServerInfoEvent(String serverTime, String serverVersion, String protocolVersion,
            String motd) {
        super(EventType.SERVER_INFO);
        this.serverTime = serverTime;
        this.serverVersion = serverVersion;
        this.protocolVersion = protocolVersion;
        this.motd = motd;
    }

    public String getServerTime() {
        return serverTime;
    }

    public void setServerTime(String serverTime) {
        this.serverTime = serverTime;
    }

    public String getServerVersion() {
        return serverVersion;
    }

    public void setServerVersion(String serverVersion) {
        this.serverVersion = serverVersion;
    }

    public String getProtocolVersion() {
        return protocolVersion;
    }

    public void setProtocolVersion(String protocolVersion) {
        this.protocolVersion = protocolVersion;
    }

    public String getMotd() {
        return motd;
    }

    public void setMotd(String motd) {
        this.motd = motd;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ServerInfoEvent that = (ServerInfoEvent) o;
        return Objects.equals(serverTime, that.serverTime) &&
               Objects.equals(serverVersion, that.serverVersion) &&
               Objects.equals(protocolVersion, that.protocolVersion) &&
               Objects.equals(motd, that.motd);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), serverTime, serverVersion, protocolVersion, motd);
    }

    @Override
    public String toString() {
        return "ServerInfoEvent{" +
               "serverTime='" + serverTime + '\'' +
               ", serverVersion='" + serverVersion + '\'' +
               ", protocolVersion='" + protocolVersion + '\'' +
               ", motd='" + motd + '\'' +
               ", type=" + getType() +
               '}';
    }
}

