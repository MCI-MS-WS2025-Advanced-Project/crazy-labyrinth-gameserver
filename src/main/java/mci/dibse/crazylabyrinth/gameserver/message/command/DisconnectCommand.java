package mci.dibse.crazylabyrinth.gameserver.message.command;

import mci.dibse.crazylabyrinth.gameserver.model.enums.CommandType;
import java.util.Objects;

public class DisconnectCommand extends Command {
    private String username;

    public DisconnectCommand() {
        super(CommandType.DISCONNECT);
    }

    public DisconnectCommand(String username) {
        super(CommandType.DISCONNECT);
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        DisconnectCommand that = (DisconnectCommand) o;
        return Objects.equals(username, that.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), username);
    }

    @Override
    public String toString() {
        return "DisconnectCommand{" +
               "username='" + username + '\'' +
               ", type=" + getType() +
               '}';
    }
}

