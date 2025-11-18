package mci.dibse.crazylabyrinth.gameserver.message.command;

import mci.dibse.crazylabyrinth.gameserver.model.enums.CommandType;

public class UsePushTwiceCommand extends Command {

    public UsePushTwiceCommand() {
        super(CommandType.USE_PUSH_TWICE);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return super.equals(o);
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }

    @Override
    public String toString() {
        return "UsePushTwiceCommand{" +
               "type=" + getType() +
               '}';
    }
}