package mci.dibse.crazylabyrinth.gameserver.message.command;

import mci.dibse.crazylabyrinth.gameserver.model.enums.CommandType;
import java.util.Objects;

public class UseSwapCommand extends Command {
    private String targetPlayerId;

    public UseSwapCommand() {
        super(CommandType.USE_SWAP);
    }

    public UseSwapCommand(String targetPlayerId) {
        super(CommandType.USE_SWAP);
        this.targetPlayerId = targetPlayerId;
    }

    public String getTargetPlayerId() {
        return targetPlayerId;
    }

    public void setTargetPlayerId(String targetPlayerId) {
        this.targetPlayerId = targetPlayerId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        UseSwapCommand that = (UseSwapCommand) o;
        return Objects.equals(targetPlayerId, that.targetPlayerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), targetPlayerId);
    }

    @Override
    public String toString() {
        return "UseSwapCommand{" +
               "targetPlayerId='" + targetPlayerId + '\'' +
               ", type=" + getType() +
               '}';
    }
}

