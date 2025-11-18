package mci.dibse.crazylabyrinth.gameserver.message.command;

import mci.dibse.crazylabyrinth.gameserver.model.enums.CommandType;
import java.util.Objects;

public class ToggleAICommand extends Command {
    private boolean enabled;

    public ToggleAICommand() {
        super(CommandType.TOGGLE_AI);
    }

    public ToggleAICommand(boolean enabled) {
        super(CommandType.TOGGLE_AI);
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ToggleAICommand that = (ToggleAICommand) o;
        return enabled == that.enabled;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), enabled);
    }

    @Override
    public String toString() {
        return "ToggleAICommand{" +
               "enabled=" + enabled +
               ", type=" + getType() +
               '}';
    }
}

