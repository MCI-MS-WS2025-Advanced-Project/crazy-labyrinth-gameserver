package mci.dibse.crazylabyrinth.gameserver.message.command;

import mci.dibse.crazylabyrinth.gameserver.model.enums.CommandType;
import java.util.Objects;

public class ConnectCommand extends Command {
    private String username;
    private String playerId;

    public ConnectCommand() {
        super(CommandType.CONNECT);
    }

    public ConnectCommand(String username, String playerId) {
        super(CommandType.CONNECT);
        this.username = username;
        this.playerId = playerId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ConnectCommand that = (ConnectCommand) o;
        return Objects.equals(username, that.username) &&
               Objects.equals(playerId, that.playerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), username, playerId);
    }

    @Override
    public String toString() {
        return "ConnectCommand{" +
               "username='" + username + '\'' +
               ", playerId='" + playerId + '\'' +
               ", type=" + getType() +
               '}';
    }
}

